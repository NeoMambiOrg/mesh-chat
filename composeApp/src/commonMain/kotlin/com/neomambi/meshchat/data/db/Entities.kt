// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Una conversación 1:1 con un peer. `peerIdHex` es la clave estable (hex del
 * `PeerID` derivado de la huella). El resto son metadatos UI (último preview,
 * unread count, nickname conocido).
 */
@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey @ColumnInfo(name = "peer_id_hex") val peerIdHex: String,
    @ColumnInfo(name = "nickname") val nickname: String?,
    @ColumnInfo(name = "avatar_seed") val avatarSeed: String,
    @ColumnInfo(name = "last_message_at") val lastMessageAt: Long,
    @ColumnInfo(name = "last_preview") val lastPreview: String,
    @ColumnInfo(name = "unread_count") val unreadCount: Int,
)

/**
 * Un mensaje individual. La FK a `conversations.peer_id_hex` con CASCADE asegura
 * que borrar una conversación arrastra todos sus mensajes en una sola operación.
 * Índice por `peer_id_hex` + timestamp para consultas paginadas por conversación.
 */
@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["peer_id_hex"],
            childColumns = ["peer_id_hex"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["peer_id_hex", "timestamp_ms"]),
        Index(value = ["delivery_status"]),
    ],
)
data class MessageEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "peer_id_hex") val peerIdHex: String,
    @ColumnInfo(name = "is_outgoing") val isOutgoing: Boolean,
    @ColumnInfo(name = "sender_name") val senderName: String,
    @ColumnInfo(name = "sender_peer_id_hex") val senderPeerIdHex: String,
    @ColumnInfo(name = "content") val content: String,
    @ColumnInfo(name = "timestamp_ms") val timestampMs: Long,
    @ColumnInfo(name = "is_encrypted") val isEncrypted: Boolean,
    /**
     * Persistimos el `DeliveryStatus` como el `name()` del enum (String). Más
     * legible al inspeccionar la BD a mano y robusto frente a reordenamientos
     * del enum (orden ordinal cambia, name no).
     */
    @ColumnInfo(name = "delivery_status") val deliveryStatus: String,
    @ColumnInfo(name = "attachment_file_name") val attachmentFileName: String?,
    @ColumnInfo(name = "attachment_mime_type") val attachmentMimeType: String?,
    @ColumnInfo(name = "attachment_size_bytes") val attachmentSizeBytes: Long?,
    @ColumnInfo(name = "attachment_local_path") val attachmentLocalPath: String?,
    /**
     * Epoch UTC ms del último intento de envío. Sirve para calcular el timeout
     * de FAILED sin tocar el [timestampMs] original (que mantiene el orden
     * cronológico estable cuando el usuario reenvía un mensaje viejo).
     * Default al insertar = `timestampMs`.
     */
    @ColumnInfo(name = "last_attempt_ms", defaultValue = "0") val lastAttemptMs: Long = 0L,
)


/**
 * Contadores agregados del nodo en la mesh. Singleton — usamos `id=1` como
 * PK fija. Los incrementos van por `UPDATE ... SET col = col + ?` para
 * evitar race conditions en lecturas-modify-write.
 */
@Entity(tableName = "mesh_stats")
data class MeshStatsEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int = 1,
    @ColumnInfo(name = "packets_relayed", defaultValue = "0") val packetsRelayed: Long = 0L,
    @ColumnInfo(name = "bytes_relayed", defaultValue = "0") val bytesRelayed: Long = 0L,
    @ColumnInfo(name = "packets_received", defaultValue = "0") val packetsReceived: Long = 0L,
    @ColumnInfo(name = "bytes_received", defaultValue = "0") val bytesReceived: Long = 0L,
    @ColumnInfo(name = "packets_sent", defaultValue = "0") val packetsSent: Long = 0L,
    @ColumnInfo(name = "bytes_sent", defaultValue = "0") val bytesSent: Long = 0L,
    @ColumnInfo(name = "messages_decrypted", defaultValue = "0") val messagesDecrypted: Long = 0L,
    @ColumnInfo(name = "peers_seen_lifetime", defaultValue = "0") val peersSeenLifetime: Long = 0L,
    @ColumnInfo(name = "session_started_at_ms", defaultValue = "0") val sessionStartedAtMs: Long = 0L,
)
