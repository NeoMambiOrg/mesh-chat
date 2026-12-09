// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Vista compuesta para la lista de chats: conversación + sus mensajes.
 * Room la rellena con `@Transaction` haciendo dos queries y joineándolas.
 */
data class ConversationWithMessages(
    @androidx.room.Embedded val conversation: ConversationEntity,
    @androidx.room.Relation(
        parentColumn = "peer_id_hex",
        entityColumn = "peer_id_hex",
    )
    val messages: List<MessageEntity>,
)

@Dao
interface ChatDao {

    // ---- conversations ----

    @Query("SELECT * FROM conversations ORDER BY last_message_at DESC")
    fun observeConversations(): Flow<List<ConversationEntity>>

    @Transaction
    @Query("SELECT * FROM conversations ORDER BY last_message_at DESC")
    fun observeConversationsWithMessages(): Flow<List<ConversationWithMessages>>

    @Query("SELECT * FROM conversations WHERE peer_id_hex = :peerIdHex LIMIT 1")
    suspend fun getConversation(peerIdHex: String): ConversationEntity?

    @Transaction
    @Query("SELECT * FROM conversations WHERE peer_id_hex = :peerIdHex LIMIT 1")
    suspend fun getConversationWithMessages(peerIdHex: String): ConversationWithMessages?

    /**
     * IMPORTANTE: `@Upsert` ejecuta INSERT y, si la PK ya existe, UPDATE — sin
     * pasar por DELETE. Si usáramos `@Insert(REPLACE)` aquí, SQLite haría
     * DELETE + INSERT y la CASCADE FK borraría todos los mensajes hijos de la
     * conversación en cada update de metadatos. Bug que detectamos al ver que
     * los mensajes del peer desaparecían al escribir respuestas.
     */
    @Upsert
    suspend fun upsertConversation(conv: ConversationEntity)

    @Query("UPDATE conversations SET unread_count = 0 WHERE peer_id_hex = :peerIdHex")
    suspend fun markRead(peerIdHex: String)

    @Query("UPDATE conversations SET nickname = :nickname WHERE peer_id_hex = :peerIdHex")
    suspend fun updateNickname(peerIdHex: String, nickname: String)

    @Query("DELETE FROM conversations WHERE peer_id_hex = :peerIdHex")
    suspend fun deleteConversation(peerIdHex: String)

    /** Reinicio de identidad: todas las conversaciones (y por cascada sus mensajes). */
    @Query("DELETE FROM conversations")
    suspend fun deleteAllConversations()

    /** Por si quedara algún mensaje huérfano sin conversación. */
    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()

    @Query("SELECT COUNT(*) FROM conversations")
    suspend fun conversationCount(): Int

    @Query("SELECT COUNT(*) FROM messages")
    suspend fun messageCount(): Int

    // ---- messages ----

    @Query(
        "SELECT * FROM messages WHERE peer_id_hex = :peerIdHex ORDER BY timestamp_ms ASC",
    )
    fun observeMessages(peerIdHex: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :id LIMIT 1")
    suspend fun getMessage(id: String): MessageEntity?

    @Query(
        "SELECT * FROM messages WHERE peer_id_hex = :peerIdHex AND is_outgoing = 1 " +
            "AND delivery_status = 'QUEUED' ORDER BY timestamp_ms ASC",
    )
    suspend fun queuedOutgoingFor(peerIdHex: String): List<MessageEntity>

    @Upsert
    suspend fun upsertMessage(message: MessageEntity)

    @Query("UPDATE messages SET delivery_status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessage(id: String)

    /**
     * Renueva el `last_attempt_ms` y baja a QUEUED al reenviar. NO toca el
     * `timestamp_ms` original — eso mantiene el mensaje en su posición
     * cronológica en la lista (ordenamos por timestampMs).
     */
    @Query(
        "UPDATE messages SET delivery_status = 'QUEUED', last_attempt_ms = :nowMs " +
            "WHERE id = :id",
    )
    suspend fun markResent(id: String, nowMs: Long)

    // ---- migración de PeerID (derivación clave privada → clave pública) ----

    @Query("UPDATE messages SET peer_id_hex = :newPeerIdHex WHERE peer_id_hex = :oldPeerIdHex")
    suspend fun repointMessages(oldPeerIdHex: String, newPeerIdHex: String)

    @Query(
        "UPDATE messages SET sender_peer_id_hex = :newPeerIdHex " +
            "WHERE sender_peer_id_hex = :oldPeerIdHex",
    )
    suspend fun repointMessageSenders(oldPeerIdHex: String, newPeerIdHex: String)

    /**
     * Re-indexa una conversación de [oldPeerIdHex] a [newPeerIdHex] preservando
     * metadatos y mensajes.
     *
     * El orden importa por la FK `messages.peer_id_hex → conversations.peer_id_hex`,
     * que es `ON DELETE CASCADE` pero **no** `ON UPDATE CASCADE`: hay que crear
     * primero la conversación destino, mover los hijos, y sólo entonces borrar la
     * fila vieja (ya sin hijos, así la cascade no arrastra nada).
     *
     * Si ya existe una conversación bajo [newPeerIdHex] — el peer ya reanunció
     * con su ID nuevo antes de que migrásemos — los mensajes viejos se fusionan
     * en ella y se conservan los metadatos más recientes.
     */
    @Transaction
    suspend fun rekeyConversation(oldPeerIdHex: String, newPeerIdHex: String) {
        if (oldPeerIdHex == newPeerIdHex) return
        val old = getConversation(oldPeerIdHex) ?: return
        val existing = getConversation(newPeerIdHex)
        val merged = if (existing == null) {
            old.copy(peerIdHex = newPeerIdHex)
        } else {
            ConversationEntity(
                peerIdHex = newPeerIdHex,
                nickname = existing.nickname ?: old.nickname,
                avatarSeed = existing.avatarSeed,
                lastMessageAt = maxOf(existing.lastMessageAt, old.lastMessageAt),
                lastPreview = if (existing.lastMessageAt >= old.lastMessageAt) {
                    existing.lastPreview
                } else {
                    old.lastPreview
                },
                unreadCount = existing.unreadCount + old.unreadCount,
            )
        }
        upsertConversation(merged)
        repointMessages(oldPeerIdHex, newPeerIdHex)
        deleteConversation(oldPeerIdHex)
        repointMessageSenders(oldPeerIdHex, newPeerIdHex)
    }

    /**
     * Operación atómica para mantener consistente la conversación + mensaje:
     * inserta/actualiza el mensaje y reescribe los campos derivados de la
     * conversación (preview, lastMessageAt, unreadCount). Si la conversación
     * no existía, la crea con valores derivados; si existía, conserva el
     * `avatarSeed` y suma 1 al unreadCount cuando el mensaje es entrante.
     */
    @Transaction
    suspend fun upsertWithConversationUpdate(
        peerIdHex: String,
        nickname: String?,
        message: MessageEntity,
        preview: String,
    ) {
        val existing = getConversation(peerIdHex)
        val newLastAt = maxOf(existing?.lastMessageAt ?: 0L, message.timestampMs)
        val newUnread = if (message.isOutgoing) existing?.unreadCount ?: 0
            else (existing?.unreadCount ?: 0) + 1
        val updated = ConversationEntity(
            peerIdHex = peerIdHex,
            nickname = nickname ?: existing?.nickname,
            avatarSeed = existing?.avatarSeed ?: peerIdHex,
            lastMessageAt = newLastAt,
            lastPreview = preview,
            unreadCount = newUnread,
        )
        upsertConversation(updated)
        upsertMessage(message)
    }
}
