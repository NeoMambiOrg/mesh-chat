// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neomambi.meshchat.AppContainer
import com.neomambi.meshchat.data.DeliveryStatus
import com.neomambi.meshchat.data.StoredAttachment
import com.neomambi.meshchat.data.StoredMessage
import com.neomambi.freedom.mesh.domain.PeerID
import com.neomambi.freedom.mesh.core.FileTooLargeException
import com.neomambi.freedom.mesh.platform.Clock
import com.neomambi.freedom.mesh.platform.Logger
import com.neomambi.freedom.mesh.protocol.ProtocolConstants
import com.neomambi.meshchat.ui.chat.ChatAttachmentUiModel
import com.neomambi.meshchat.ui.chat.ChatMessageUiModel
import com.neomambi.meshchat.ui.chat.ChatTransportSnapshot
import com.neomambi.meshchat.ui.chat.ComposerDrafts
import kotlinx.coroutines.flow.combine
import com.neomambi.freedom.mesh.util.toHexString
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes

/**
 * ViewModel de una conversación 1:1 con [peerId].
 *
 *  - Lee el historial desde [com.neomambi.meshchat.data.ChatStore], que
 *    persiste en disco (multiplatform-settings). Los mensajes sobreviven a
 *    reinicios y a desconexiones del peer.
 *  - Observa `MeshService.incomingChat` para mensajes nuevos y los persiste.
 *  - Envío con peer offline: el mensaje se guarda como `QUEUED` y el outbox
 *    flusher (en [MeshStateViewModel]) lo reintenta cuando el peer reconecta.
 */
private const val TAG = "ChatConversationVM"

class ChatConversationViewModel(
    private val container: AppContainer,
    val peerId: PeerID,
) : ViewModel() {

    private val peerIdHex: String = peerId.toHex()

    /** Borrador del composer de esta conversación (ver [ComposerDrafts]). */
    var draft: String
        get() = ComposerDrafts.get(peerIdHex)
        set(value) = ComposerDrafts.set(peerIdHex, value)

    /**
     * Lista de mensajes UI, derivada de [ChatStore.conversations] filtrada por
     * [peerIdHex]. Esto hace que cualquier actualización del store (incluyendo
     * desde otros componentes — outbox flusher, ingest del MeshService) se
     * refleje automáticamente.
     */
    val messages: StateFlow<List<ChatMessageUiModel>> = container.chatStore.conversations
        .map { all -> all.firstOrNull { it.peerIdHex == peerIdHex }?.messages.orEmpty().map { it.toUi() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val peerDisplayName: String
        get() = container.meshService.peers.value[peerId]?.displayName()
            ?: container.chatStore.get(peerIdHex)?.nickname
            ?: peerIdHex.take(8)

    val peerAvatarSeed: String = peerIdHex

    val isConnected: StateFlow<Boolean> = container.meshService.peers
        .map { it[peerId]?.isDirectlyConnected == true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /**
     * Última vez que vimos a este peer (por ANNOUNCE directo o relayed).
     * Sólo lo emitimos cuando el peer está en el mapa pero SIN conexión
     * directa — para que la UI muestre "Visto hace Xs" en el lapso entre
     * que se cae el link y el INACTIVITY_TIMEOUT_MS lo saca del catálogo.
     * Si llegó LEAVE, el peer ya no está en el mapa → emitimos `null` y
     * la UI muestra "no visible" directamente.
     */
    val lastSeenMs: StateFlow<Long?> = container.meshService.peers
        .map { peers ->
            val peer = peers[peerId] ?: return@map null
            if (peer.isDirectlyConnected) null else peer.lastSeenMs
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** True si el contacto se escaneó cara-a-cara por QR (palomita en avatar). */
    val isVerified: StateFlow<Boolean> = container.contactKeyStore.entries
        .map { it[peerIdHex]?.isVerified == true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /**
     * Estado live del transporte para el modal "Información avanzada". Combina
     * peers, links BLE y estado del relay en un snapshot inmutable que el modal
     * consume al abrir.
     */
    val transportSnapshot: StateFlow<ChatTransportSnapshot> = combine(
        container.meshService.peers,
        container.bleTransport.connectedLinks,
        container.relayClient.state,
    ) { peers, bleLinks, relay ->
        // El estado de la sesión Noise no es un Flow — lo leemos puntual.
        // Ligera tearing posible entre llamadas pero suficiente para debug.
        val session = container.noiseSessions.getOrCreate(peerId)
        val sessionState = when {
            session.isEstablished -> "established"
            session.isInitiating -> "handshaking (initiator)"
            session.isResponding -> "handshaking (responder)"
            session.isNone -> "none"
            session.hasFailed -> "failed: ${session.failureReason ?: "?"}"
            else -> "unknown"
        }
        ChatTransportSnapshot(
            isPeerDirectlyConnected = peers[peerId]?.isDirectlyConnected == true,
            bleLinkCount = bleLinks.size,
            relayConnected = relay is com.neomambi.freedom.mesh.relay.RelayState.Connected,
            peerIdHex = peerIdHex,
            noiseSessionState = sessionState,
            peerInCatalog = peers.containsKey(peerId),
            bleLinkIds = bleLinks.toList(),
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        ChatTransportSnapshot(
            isPeerDirectlyConnected = false,
            bleLinkCount = 0,
            relayConnected = false,
            peerIdHex = peerIdHex,
            noiseSessionState = "unknown",
            peerInCatalog = false,
        ),
    )

    init {
        // Marca la conversación como leída al abrir. La persistencia de
        // mensajes entrantes la maneja [com.neomambi.offlinechat.data.MessageIngestor]
        // a nivel de container — esta VM sólo lee del store via la lista
        // `messages` derivada.
        container.chatStore.markRead(peerIdHex)

        // READ_RECEIPTs: cuando la conversación está abierta, observamos los
        // mensajes entrantes y mandamos un ack de "leído" al peer por cada
        // uno cuyo id aún no hayamos confirmado. Usamos un set local para no
        // mandar duplicados aunque la VM se recomponga.
        viewModelScope.launch {
            val acked = mutableSetOf<String>()
            messages.collect { list ->
                for (m in list) {
                    if (m.isOutgoing) continue
                    if (m.id in acked) continue
                    acked += m.id
                    runCatching {
                        container.meshService.sendAck(
                            to = peerId,
                            messageId = m.id,
                            kind = com.neomambi.freedom.mesh.core.DeliveryAck.Kind.READ,
                        )
                    }
                }
            }
        }

        // Timeout de entrega: SENT que lleva más de DELIVERY_TIMEOUT_MS desde
        // su último intento sin pasar a DELIVERED/READ se baja a QUEUED.
        // Antes lo marcábamos FAILED y el usuario tenía que reenviar a mano,
        // pero con offline-first mesh eso es UX hostil — el mensaje puede
        // entregarse perfectamente cuando el peer vuelva minutos después.
        // El flusher periódico (en MeshStateViewModel) re-intenta los QUEUED
        // cada ~30s mientras haya transport.
        viewModelScope.launch {
            while (isActive) {
                delay(DELIVERY_TIMEOUT_TICK_MS)
                val now = Clock.nowMillis()
                val conv = container.chatStore.get(peerIdHex) ?: continue
                for (m in conv.messages) {
                    if (m.isOutgoing &&
                        m.deliveryStatus == DeliveryStatus.SENT &&
                        now - m.lastAttemptMs > DELIVERY_TIMEOUT_MS
                    ) {
                        container.chatStore.updateMessageStatus(peerIdHex, m.id, DeliveryStatus.QUEUED)
                    }
                }
            }
        }
    }

    /**
     * Reenvía manualmente un mensaje que quedó FAILED. Lo regresa a QUEUED y
     * lo intenta enviar de inmediato si hay conexión, o lo deja para que el
     * outbox flusher lo retome cuando el peer vuelva.
     */
    /** Borra un mensaje sólo de este dispositivo. La otra parte conserva su copia. */
    fun deleteMessage(messageId: String) {
        container.chatStore.deleteMessage(peerIdHex, messageId)
    }

    fun resend(messageId: String) {
        val msg = container.chatStore.get(peerIdHex)?.messages?.firstOrNull { it.id == messageId } ?: return
        if (!msg.isOutgoing) return
        // markResent baja a QUEUED y renueva el lastAttemptMs; conserva el
        // timestampMs original, así el mensaje se queda en su posición
        // cronológica en la lista en lugar de saltar al final. El peer
        // dedupea por id si ya lo había recibido (no duplica visualmente).
        container.chatStore.markResent(peerIdHex, messageId, Clock.nowMillis())
        // Gate igual que sendText: con ANY link de mesh disponible, intentamos
        // — el protocolo se encarga del routing aunque el peer no esté direct.
        if (container.bleTransport.connectedLinks.value.isNotEmpty()) {
            // Reset incondicional de la sesión Noise para el retry. Sin esto,
            // si la sesión local se ve `Established` pero el peer reseteó sus
            // claves sin que detectáramos el disconnect, el envío cifrado se
            // descarta silenciosamente y el retry sigue fallando. El peer
            // dedupea por messageId, así que un re-handshake "innecesario"
            // no duplica el mensaje; solo cuesta ~1s adicional. Ver
            // `MeshService.resetSessionForRetry` para la justificación.
            container.meshService.resetSessionForRetry(peerId)
            viewModelScope.launch {
                runCatching {
                    if (msg.attachment != null) {
                        val bytes = runCatching { container.fileSystem.read(msg.attachment.localPath) }.getOrNull()
                        if (bytes != null && bytes.isNotEmpty()) {
                            container.meshService.sendFile(
                                to = peerId,
                                fileName = msg.attachment.fileName,
                                mimeType = msg.attachment.mimeType,
                                content = bytes,
                                messageId = msg.id,
                            )
                        }
                    } else {
                        container.meshService.sendPrivate(
                            to = peerId,
                            content = msg.content,
                            messageId = msg.id,
                            // Preservamos el timestamp original para que el
                            // receptor coloque el reenvío en su lugar cronológico,
                            // no al final del chat.
                            originalTimestampMs = msg.timestampMs,
                        )
                    }
                }.onSuccess {
                    container.chatStore.updateMessageStatus(peerIdHex, msg.id, DeliveryStatus.SENT)
                }.onFailure {
                    Logger.warn(TAG, "resend failed: ${it.message}")
                }
            }
        }
    }

    private companion object {
        /** Tras este tiempo sin DELIVERED, marcamos el mensaje como FAILED. */
        const val DELIVERY_TIMEOUT_MS = 30_000L
        /** Periodo del bucle que evalúa timeouts. */
        const val DELIVERY_TIMEOUT_TICK_MS = 5_000L
    }

    fun sendText(content: String) {
        if (content.isBlank()) return
        // Gate de mesh: si tenemos AL MENOS un link BLE arriba, dejamos que la
        // capa mesh haga el routing — el paquete puede llegar al destinatario
        // por relay vía un tercer peer con TTL > 0 (ver `relayPolicy.shouldRelay`
        // + `storeAndForward.store/drainFor` en MeshService). Sólo cuando NO
        // tenemos conectividad ninguna (BLE off, 0 peers) lo dejamos local en
        // QUEUED para que el outbox flusher lo retome al primer reconnect.
        // Gate de transporte: BLE (links directos arriba) O Relay (WS al
        // server activo). Antes mirábamos sólo BLE y dejábamos al usuario
        // mandando QUEUED aunque el relay estuviera Connected — el server
        // nunca veía SEND. Si cualquiera de los dos transports está vivo,
        // dejamos que la capa mesh haga el routing (broadcast a ambos
        // simultáneamente; el dedup del receptor filtra duplicados).
        val hasAnyMesh = container.bleTransport.connectedLinks.value.isNotEmpty() ||
            container.relayClient.state.value is com.neomambi.freedom.mesh.relay.RelayState.Connected
        val msg = StoredMessage(
            id = newId(),
            isOutgoing = true,
            senderName = container.identityManager.nickname.value.ifBlank { "Yo" },
            senderPeerIdHex = container.identityManager.identity.value?.peerID?.toHex().orEmpty(),
            content = content,
            timestampMs = Clock.nowMillis(),
            isEncrypted = hasAnyMesh,
            deliveryStatus = if (hasAnyMesh) DeliveryStatus.SENT else DeliveryStatus.QUEUED,
        )
        container.chatStore.upsertMessage(peerIdHex, peerNicknameOrNull(), msg)


        if (!hasAnyMesh) {
            Logger.info(TAG, "queued msg ${msg.id} (no mesh connectivity)")
            return
        }
        viewModelScope.launch {
            runCatching {
                container.meshService.sendPrivate(
                    to = peerId,
                    content = content,
                    messageId = msg.id,
                    originalTimestampMs = msg.timestampMs,
                )
            }.onFailure {
                Logger.warn(TAG, "sendPrivate failed: ${it.message}")
                container.chatStore.updateMessageStatus(peerIdHex, msg.id, DeliveryStatus.QUEUED)
            }
        }
    }

    fun sendImage(rawBytes: ByteArray, fileName: String) {
        viewModelScope.launch {
            val scaled = container.imageScaler.scaleJpeg(rawBytes, maxEdgePx = 512, quality = 75)
            trySendFile(
                fileName = fileName.ifBlank { "imagen.jpg" },
                mimeType = "image/jpeg",
                content = scaled,
            )
        }
    }

    /**
     * Persiste el archivo en `cacheDir` local antes de subirlo, para que el
     * preview del bubble outgoing siga funcionando si se reinicia la app.
     */
    private suspend fun trySendFile(fileName: String, mimeType: String, content: ByteArray) {
        try {
            if (content.size > ProtocolConstants.MAX_FILE_TRANSFER_BYTES) {
                throw FileTooLargeException(content.size, ProtocolConstants.MAX_FILE_TRANSFER_BYTES)
            }
            val localPath = persistLocalAttachment(fileName, content)
            val attachment = StoredAttachment(
                fileName = fileName,
                mimeType = mimeType,
                sizeBytes = content.size.toLong(),
                localPath = localPath,
            )
            // Mismo gate de mesh que sendText: con ANY link arriba intentamos
            // routing por mesh (relay + store-and-forward), no exigimos que el
            // peer esté direct-connected.
            // Gate de transporte: BLE (links directos arriba) O Relay (WS al
        // server activo). Antes mirábamos sólo BLE y dejábamos al usuario
        // mandando QUEUED aunque el relay estuviera Connected — el server
        // nunca veía SEND. Si cualquiera de los dos transports está vivo,
        // dejamos que la capa mesh haga el routing (broadcast a ambos
        // simultáneamente; el dedup del receptor filtra duplicados).
        val hasAnyMesh = container.bleTransport.connectedLinks.value.isNotEmpty() ||
            container.relayClient.state.value is com.neomambi.freedom.mesh.relay.RelayState.Connected
            val msg = StoredMessage(
                id = newId(),
                isOutgoing = true,
                senderName = container.identityManager.nickname.value.ifBlank { "Yo" },
                senderPeerIdHex = container.identityManager.identity.value?.peerID?.toHex().orEmpty(),
                content = "",
                timestampMs = Clock.nowMillis(),
                isEncrypted = hasAnyMesh,
                deliveryStatus = if (hasAnyMesh) DeliveryStatus.SENT else DeliveryStatus.QUEUED,
                attachment = attachment,
            )
            container.chatStore.upsertMessage(peerIdHex, peerNicknameOrNull(), msg)

            if (!hasAnyMesh) {
                Logger.info(TAG, "queued attachment ${msg.id} (no mesh connectivity)")
                return
            }
            container.meshService.sendFile(
                to = peerId,
                fileName = fileName,
                mimeType = mimeType,
                content = content,
                messageId = msg.id,
            )
        } catch (e: FileTooLargeException) {
            Logger.warn(TAG, "file too large ${e.sizeBytes}/${e.maxBytes}")
            val maxMb = e.maxBytes / (1024 * 1024)
            _snackbarEvents.tryEmit("Archivo demasiado grande. Máximo $maxMb MB.")
        } catch (e: Throwable) {
            Logger.error(TAG, "sendFile failed", e)
            _snackbarEvents.tryEmit("No se pudo enviar el adjunto: ${e.message ?: "error"}")
        }
    }

    private fun persistLocalAttachment(fileName: String, bytes: ByteArray): String {
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val path = "${container.fileSystem.documentsDir()}/chat-out/${peerIdHex}/${Clock.nowMillis()}-$safeName"
        container.fileSystem.write(path, bytes)
        return path
    }

    // -------- Voice recording (hold-to-record) --------

    private val _recordingDurationMs = MutableStateFlow<Long?>(null)
    val recordingDurationMs: StateFlow<Long?> = _recordingDurationMs.asStateFlow()

    private var recordingPath: String? = null
    private var recordingStartMs: Long = 0L
    private var recordingTimerJob: Job? = null

    fun startVoiceRecording() {
        if (_recordingDurationMs.value != null) return
        viewModelScope.launch {
            // Pide RECORD_AUDIO (o el equivalente iOS via AVAudioSession). Sin
            // este grant Android lanza `setAudioSource failed` y iOS deja
            // silencio. Si el usuario rechaza, snackbar y aborta.
            val perm = container.permissions.requestAll(
                setOf(com.neomambi.meshchat.platform.PermissionGroup.MICROPHONE)
            )[com.neomambi.meshchat.platform.PermissionGroup.MICROPHONE]?.status
            if (perm != com.neomambi.meshchat.platform.PermissionStatus.GRANTED) {
                _snackbarEvents.tryEmit("Concede el permiso de micrófono para grabar notas de voz.")
                return@launch
            }

            val timestamp = Clock.nowMillis()
            val path = "${container.fileSystem.cacheDir()}/outgoing/voice-$timestamp.m4a"
            recordingPath = path
            recordingStartMs = timestamp
            _recordingDurationMs.value = 0L

            runCatching {
                container.audioRecorder.startRecording(path, 2.minutes)
            }.onFailure { e ->
                Logger.error(TAG, "startRecording failed", e)
                recordingPath = null
                _recordingDurationMs.value = null
                _snackbarEvents.tryEmit("No se pudo iniciar la grabación.")
                return@launch
            }
            recordingTimerJob = launch {
                while (isActive) {
                    delay(200)
                    _recordingDurationMs.value = Clock.nowMillis() - recordingStartMs
                }
            }
        }
    }

    fun stopVoiceRecordingAndSend() {
        val path = recordingPath ?: return
        recordingPath = null
        recordingTimerJob?.cancel()
        recordingTimerJob = null
        _recordingDurationMs.value = null

        viewModelScope.launch {
            val capture = container.audioRecorder.stopRecording()
            if (capture == null || capture.durationMs < 1_000L) {
                runCatching { container.fileSystem.delete(path) }
                return@launch
            }
            val bytes = runCatching { container.fileSystem.read(capture.path) }.getOrNull()
            if (bytes == null || bytes.isEmpty()) {
                runCatching { container.fileSystem.delete(capture.path) }
                return@launch
            }
            val durSec = (capture.durationMs / 1000L).toInt()
            trySendFile(
                fileName = "voice-${durSec}s.m4a",
                mimeType = capture.mimeType,
                content = bytes,
            )
            runCatching { container.fileSystem.delete(capture.path) }
        }
    }

    fun cancelVoiceRecording() {
        val path = recordingPath ?: return
        recordingPath = null
        recordingTimerJob?.cancel()
        recordingTimerJob = null
        _recordingDurationMs.value = null

        viewModelScope.launch {
            container.audioRecorder.cancelRecording()
            runCatching { container.fileSystem.delete(path) }
        }
    }

    // -------- internals --------

    private fun peerNicknameOrNull(): String? =
        container.meshService.peers.value[peerId]?.nickname
            ?: container.chatStore.get(peerIdHex)?.nickname

    private fun newId(): String =
        com.neomambi.freedom.mesh.crypto.PrimitivesProvider.secureRandom(16).toHexString()

    private fun com.neomambi.freedom.mesh.core.PeerManager.KnownPeer.displayName(): String =
        nickname?.takeIf { it.isNotBlank() } ?: peerId.toHex().take(8)

    private fun StoredMessage.toUi(): ChatMessageUiModel = ChatMessageUiModel(
        id = id,
        senderName = senderName,
        senderSeed = senderPeerIdHex,
        isOutgoing = isOutgoing,
        content = content,
        timestampLabel = formatTime(timestampMs),
        isEncrypted = isEncrypted,
        attachment = attachment?.let {
            ChatAttachmentUiModel(
                fileName = it.fileName,
                mimeType = it.mimeType,
                sizeBytes = it.sizeBytes,
                localPath = it.localPath,
            )
        },
        deliveryStatus = deliveryStatus,
        timestampMs = timestampMs,
        lastAttemptMs = lastAttemptMs,
    )

    /**
     * Convierte epoch UTC ms a `HH:mm` en la zona horaria local del dispositivo.
     * Antes `(ms / 1000) % 86400` daba UTC-day-second, lo cual era confuso para
     * el usuario (mostraba la hora en GMT en vez de hora local).
     */
    private fun formatTime(ms: Long): String {
        val instant = Instant.fromEpochMilliseconds(ms)
        val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        val hh = local.hour.toString().padStart(2, '0')
        val mm = local.minute.toString().padStart(2, '0')
        return "$hh:$mm"
    }
}
