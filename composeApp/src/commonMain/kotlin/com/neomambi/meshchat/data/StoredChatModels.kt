// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data

import kotlinx.serialization.Serializable

/**
 * Modelos persistidos. Versionados implícitamente vía `@SerialName` + tolerancia
 * a campos faltantes (`isLenient = true` en el JSON config). Si en el futuro
 * cambia el esquema, añadir campos opcionales con default.
 */

@Serializable
enum class DeliveryStatus {
    /** Persistido localmente; sin conexión con el peer todavía. Se reintenta al reconectar. */
    QUEUED,
    /** Enviado por la mesh; sin confirmación de entrega aún. */
    SENT,
    /** El otro lado confirmó recepción vía `NoisePayload.Type.DELIVERED`. */
    DELIVERED,
    /** El otro lado abrió el chat y vió el mensaje (`READ_RECEIPT`). */
    READ,
    /** Falló — el peer nunca confirmó dentro del timeout (~30s tras SENT). */
    FAILED,
}

@Serializable
data class StoredAttachment(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val localPath: String,
)

@Serializable
data class StoredMessage(
    val id: String,
    val isOutgoing: Boolean,
    val senderName: String,
    val senderPeerIdHex: String,
    val content: String,
    /** Epoch UTC ms del envío original. Inmutable — define el orden en la lista. */
    val timestampMs: Long,
    val isEncrypted: Boolean = false,
    val deliveryStatus: DeliveryStatus = DeliveryStatus.SENT,
    val attachment: StoredAttachment? = null,
    /**
     * Epoch UTC ms del último intento (envío inicial o reenvío). Sólo se usa
     * para calcular el timeout `SENT → FAILED`; el orden visual sigue dependiendo
     * de [timestampMs] para no mover mensajes viejos al reenviarlos.
     */
    val lastAttemptMs: Long = timestampMs,
)

@Serializable
data class StoredConversation(
    val peerIdHex: String,
    val nickname: String? = null,
    val avatarSeed: String = peerIdHex,
    val lastMessageAt: Long = 0L,
    val lastPreview: String = "",
    val unreadCount: Int = 0,
    val messages: List<StoredMessage> = emptyList(),
)
