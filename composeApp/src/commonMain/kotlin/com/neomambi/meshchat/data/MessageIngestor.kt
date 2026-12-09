// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data

import com.neomambi.freedom.mesh.identity.IdentityManager
import com.neomambi.freedom.mesh.core.DeliveryAck
import com.neomambi.freedom.mesh.core.IncomingChatMessage
import com.neomambi.freedom.mesh.core.MeshService
import com.neomambi.meshchat.notifications.MessageNotificationManager
import com.neomambi.freedom.mesh.platform.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Componente top-level que escucha [MeshService.incomingChat] y persiste cada
 * mensaje **privado** entrante (o el eco propio outgoing) en el [ChatStore].
 *
 * ¿Por qué es necesario? Antes la persistencia vivía dentro de
 * [com.neomambi.meshchat.viewmodel.ChatConversationViewModel.init], lo que
 * implicaba que **sólo** se persistía mientras el usuario tenía abierta la
 * conversación con ese peer. Si llegaba un mensaje de alguien con quien aún
 * no habíamos chateado, el `SharedFlow` no tenía colector y el mensaje se
 * descartaba — nunca aparecía en la lista de chats.
 *
 * Este ingestor corre desde el arranque de la app (vía [AppContainer]) y vive
 * durante toda la sesión, así que captura cualquier mensaje entrante
 * independientemente de la UI activa.
 */
class MessageIngestor(
    private val meshService: MeshService,
    private val chatStore: ChatStore,
    private val identityManager: IdentityManager,
    private val notifications: MessageNotificationManager,
    private val scope: CoroutineScope,
) {

    private var job: Job? = null
    private var ackJob: Job? = null

    fun start() {
        if (job == null) {
            job = scope.launch {
                meshService.incomingChat.collect { msg -> ingest(msg) }
            }
        }
        if (ackJob == null) {
            ackJob = scope.launch {
                meshService.deliveryAcks.collect { ack -> ingestAck(ack) }
            }
        }
    }

    fun stop() {
        job?.cancel(); job = null
        ackJob?.cancel(); ackJob = null
    }

    /**
     * Procesa un ack de entrega/lectura recibido del peer. Transiciona el
     * estado del mensaje saliente correspondiente:
     *  - DELIVERED → status = DELIVERED.
     *  - READ → status = READ.
     * No degrada: si el mensaje ya está READ, una llegada DELIVERED tardía
     * no lo regresa a DELIVERED.
     */
    private fun ingestAck(ack: DeliveryAck) {
        val peerIdHex = ack.from.toHex()
        val conv = chatStore.get(peerIdHex) ?: return
        val msg = conv.messages.firstOrNull { it.id == ack.messageId && it.isOutgoing } ?: return
        val target = when (ack.kind) {
            DeliveryAck.Kind.DELIVERED -> DeliveryStatus.DELIVERED
            DeliveryAck.Kind.READ -> DeliveryStatus.READ
        }
        // Orden lógico: SENT < DELIVERED < READ. No retrocedemos.
        val order = mapOf(
            DeliveryStatus.QUEUED to 0,
            DeliveryStatus.FAILED to 0,
            DeliveryStatus.SENT to 1,
            DeliveryStatus.DELIVERED to 2,
            DeliveryStatus.READ to 3,
        )
        if ((order[target] ?: 0) <= (order[msg.deliveryStatus] ?: 0)) return
        chatStore.updateMessageStatus(peerIdHex, msg.id, target)
    }

    private fun ingest(msg: IncomingChatMessage) {
        // Sólo persistimos privados (1:1). Los públicos no tienen "conversación"
        // todavía — irían a una sala global en una futura iteración.
        if (!msg.isPrivate) return

        // Ecos propios: ya fueron persistidos por el ViewModel emisor en su
        // llamada a `sendText`/`sendImage` ANTES de mandar al wire. Aquí
        // `msg.sender == myPeerId` (es nuestro echoLocally), así que si los
        // persistiéramos crearíamos una conversación fantasma bajo nuestro
        // propio peerIdHex con copias de los mensajes salientes. El usuario
        // veía "dos chats con los mismos mensajes" exactamente por esto.
        if (msg.isOwnEcho) return

        // Para mensajes entrantes, `msg.sender` apunta al peer remoto.
        val peerIdHex = msg.sender.toHex()

        val stored = StoredMessage(
            id = msg.messageId ?: "${msg.timestampMs}-$peerIdHex",
            isOutgoing = false,
            senderName = msg.nickname?.takeIf { it.isNotBlank() } ?: peerIdHex.take(8),
            senderPeerIdHex = peerIdHex,
            content = msg.content,
            timestampMs = msg.timestampMs,
            isEncrypted = msg.isEncrypted,
            deliveryStatus = DeliveryStatus.SENT,
            attachment = msg.attachment?.let {
                StoredAttachment(
                    fileName = it.fileName,
                    mimeType = it.mimeType,
                    sizeBytes = it.sizeBytes,
                    localPath = it.localPath,
                )
            },
        )

        // Dedup: upsertMessage reemplaza por id si ya existía la fila.
        val nickname = msg.nickname ?: chatStore.get(peerIdHex)?.nickname
        chatStore.upsertMessage(peerIdHex, nickname, stored)
        Logger.info(
            "MessageIngestor",
            "persisted msg ${stored.id} from $peerIdHex outgoing=${msg.isOwnEcho}",
        )

        // Aviso al manager — él decide si dispara la notif local según
        // foreground/background y chat activo. El nick que pasamos es el
        // mejor disponible: ANNOUNCE en vivo > conversación persistida.
        notifications.onMessageReceived(peerIdHex, nickname)

    }
}
