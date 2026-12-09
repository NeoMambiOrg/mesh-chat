// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data

import com.neomambi.meshchat.data.db.ChatDao
import com.neomambi.meshchat.data.db.ConversationWithMessages
import com.neomambi.meshchat.data.db.MessageEntity
import com.neomambi.meshchat.data.db.ioDispatcher
import com.neomambi.freedom.mesh.platform.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Persistencia local de conversaciones y mensajes vía Room (multiplatform).
 *
 * Mantiene **la misma superficie pública** que la implementación previa
 * basada en `multiplatform-settings` + JSON, para no romper a los callers:
 *  - `conversations: StateFlow<List<StoredConversation>>` — observable reactivo
 *    derivado del `Flow<List<ConversationWithMessages>>` del DAO.
 *  - `get(peerIdHex)` — snapshot síncrono desde el StateFlow.
 *  - `upsertMessage/markRead/delete/updateMessageStatus/touchNickname/queuedOutboxFor`
 *    — internamente lanzan corutinas contra el DAO suspend.
 *
 * Ventajas vs. JSON blob:
 *  - Escritura incremental por mensaje (no reescribimos toda la conversación
 *    en cada inserción → O(1) vs. O(N) previo).
 *  - Índices reales sobre `peer_id_hex`, `timestamp_ms`, `delivery_status`.
 *  - Cascada FK al borrar conversación.
 *  - Crece bien hacia features futuras (FTS, paginación, etc).
 */
class ChatStore(
    private val dao: ChatDao,
    private val scope: CoroutineScope = CoroutineScope(ioDispatcher),
) {

    val conversations: StateFlow<List<StoredConversation>> =
        dao.observeConversationsWithMessages()
            .map { rows -> rows.map { it.toStored() } }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    /** Snapshot síncrono. Lee del cache del StateFlow (siempre actualizado por el Flow). */
    fun get(peerIdHex: String): StoredConversation? =
        conversations.value.firstOrNull { it.peerIdHex == peerIdHex }

    /**
     * Inserta o actualiza un mensaje en la conversación [peerIdHex]. Crea la
     * conversación si no existía. Si ya existía un mensaje con el mismo `id`
     * lo reemplaza (útil para flips `QUEUED → SENT` o reenvíos dedupeados
     * por id en el receptor).
     */
    fun upsertMessage(peerIdHex: String, nickname: String?, message: StoredMessage) {
        scope.launch {
            dao.upsertWithConversationUpdate(
                peerIdHex = peerIdHex,
                nickname = nickname,
                message = message.toEntity(peerIdHex),
                preview = message.previewText(),
            )
        }
    }

    /**
     * Borra todas las conversaciones y mensajes, esperando a que la base lo
     * confirme. Devuelve `true` sólo si después no queda ninguna fila: el
     * reinicio de identidad no debe dar por borrado lo que sigue en disco.
     */
    suspend fun wipeAll(): Boolean {
        dao.deleteAllConversations()
        dao.deleteAllMessages()
        return dao.conversationCount() == 0 && dao.messageCount() == 0
    }

    fun markRead(peerIdHex: String) {
        scope.launch { dao.markRead(peerIdHex) }
    }

    fun delete(peerIdHex: String) {
        scope.launch { dao.deleteConversation(peerIdHex) }
    }

    /**
     * Borra un mensaje individual del store local. No notifica al peer
     * (es delete-for-me); el peer mantiene su copia. Si era el último
     * mensaje de la conversación, el resto sigue intacto.
     */
    fun deleteMessage(peerIdHex: String, messageId: String) {
        scope.launch {
            val msg = dao.getMessage(messageId) ?: return@launch
            if (msg.peerIdHex != peerIdHex) return@launch
            dao.deleteMessage(messageId)
        }
    }

    fun updateMessageStatus(peerIdHex: String, messageId: String, status: DeliveryStatus) {
        scope.launch {
            // Sólo escribimos si el id corresponde a un mensaje del peer
            // indicado. Defensa contra calls erróneos cross-peer.
            val current = dao.getMessage(messageId) ?: return@launch
            if (current.peerIdHex != peerIdHex) return@launch
            dao.updateStatus(messageId, status.name)
        }
    }

    /**
     * Marca un mensaje como QUEUED para reenvío y renueva su `lastAttemptMs`
     * a [nowMs]. NO toca su `timestampMs` original — el mensaje conserva su
     * posición cronológica en la lista pero el timeout de FAILED se calcula
     * desde el nuevo intento.
     */
    fun markResent(peerIdHex: String, messageId: String, nowMs: Long) {
        scope.launch {
            val current = dao.getMessage(messageId) ?: return@launch
            if (current.peerIdHex != peerIdHex) return@launch
            dao.markResent(messageId, nowMs)
        }
    }

    fun touchNickname(peerIdHex: String, nickname: String?) {
        val nick = nickname?.takeIf { it.isNotBlank() } ?: return
        scope.launch {
            val existing = dao.getConversation(peerIdHex) ?: return@launch
            if (existing.nickname == nick) return@launch
            dao.updateNickname(peerIdHex, nick)
        }
    }

    /**
     * Lee los mensajes QUEUED para [peerIdHex]. Sincrónico — usado por el
     * outbox flusher después de la transición online. Bloquea brevemente la
     * corutina caller; aceptable porque el flusher ya corre en un scope
     * dedicado y la query es indexed.
     */
    fun queuedOutboxFor(peerIdHex: String): List<StoredMessage> = runBlocking {
        dao.queuedOutgoingFor(peerIdHex).map { it.toStored() }
    }
}

// ---------------- mapeos entity <-> data ----------------

private fun ConversationWithMessages.toStored(): StoredConversation = StoredConversation(
    peerIdHex = conversation.peerIdHex,
    nickname = conversation.nickname,
    avatarSeed = conversation.avatarSeed,
    lastMessageAt = conversation.lastMessageAt,
    lastPreview = conversation.lastPreview,
    unreadCount = conversation.unreadCount,
    messages = messages.sortedBy { it.timestampMs }.map { it.toStored() },
)

private fun MessageEntity.toStored(): StoredMessage = StoredMessage(
    id = id,
    isOutgoing = isOutgoing,
    senderName = senderName,
    senderPeerIdHex = senderPeerIdHex,
    content = content,
    timestampMs = timestampMs,
    isEncrypted = isEncrypted,
    deliveryStatus = runCatching { DeliveryStatus.valueOf(deliveryStatus) }.getOrElse {
        Logger.warn("ChatStore", "Unknown deliveryStatus=$deliveryStatus, defaulting to SENT")
        DeliveryStatus.SENT
    },
    attachment = if (attachmentFileName != null && attachmentMimeType != null &&
        attachmentSizeBytes != null && attachmentLocalPath != null
    ) {
        StoredAttachment(
            fileName = attachmentFileName,
            mimeType = attachmentMimeType,
            sizeBytes = attachmentSizeBytes,
            localPath = attachmentLocalPath,
        )
    } else null,
    // Default 0 viene de la migración v1→v2 (filas existentes); usamos timestampMs
    // como fallback razonable para que el timeout no las marque FAILED de inmediato.
    lastAttemptMs = if (lastAttemptMs > 0L) lastAttemptMs else timestampMs,
)

private fun StoredMessage.toEntity(peerIdHex: String): MessageEntity = MessageEntity(
    id = id,
    peerIdHex = peerIdHex,
    isOutgoing = isOutgoing,
    senderName = senderName,
    senderPeerIdHex = senderPeerIdHex,
    content = content,
    timestampMs = timestampMs,
    isEncrypted = isEncrypted,
    deliveryStatus = deliveryStatus.name,
    attachmentFileName = attachment?.fileName,
    attachmentMimeType = attachment?.mimeType,
    attachmentSizeBytes = attachment?.sizeBytes,
    attachmentLocalPath = attachment?.localPath,
    lastAttemptMs = lastAttemptMs,
)

private fun StoredMessage.previewText(): String = when {
    attachment != null -> when {
        attachment.mimeType.startsWith("image/") -> "📷 Foto"
        attachment.mimeType.startsWith("audio/") -> "🎙 Nota de voz"
        else -> "📎 ${attachment.fileName}"
    }
    content.isNotBlank() -> content
    else -> ""
}
