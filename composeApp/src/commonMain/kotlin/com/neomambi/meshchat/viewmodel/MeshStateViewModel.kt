// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neomambi.meshchat.AppContainer
import com.neomambi.meshchat.data.ChatStore
import com.neomambi.meshchat.data.DeliveryStatus
import com.neomambi.freedom.mesh.domain.PeerID
import com.neomambi.freedom.mesh.identity.ContactShareUrl
import com.neomambi.freedom.mesh.core.PeerManager
import com.neomambi.meshchat.platform.AppLifecycleState
import com.neomambi.freedom.mesh.platform.Logger
import com.neomambi.meshchat.platform.PermissionGroup
import com.neomambi.meshchat.platform.PermissionStatus
import com.neomambi.freedom.mesh.platform.Clock
import com.neomambi.meshchat.ui.chat.ChatListItemUiModel
import com.neomambi.meshchat.ui.profile.PeerProfileUiModel
import com.neomambi.meshchat.ui.stats.StatsUiModel
import com.neomambi.freedom.mesh.util.hexToByteArray
import com.neomambi.freedom.mesh.util.toHexString
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * ViewModel raíz. Expone el estado global de la mesh y de la app al árbol Compose.
 * Se construye una sola vez en la entry composable [com.neomambi.meshchat.App].
 */
class MeshStateViewModel(private val container: AppContainer) : ViewModel() {

    val nickname: StateFlow<String> = container.identityManager.nickname

    val fingerprint: String?
        get() = container.identityManager.identity.value?.fingerprint

    val peerIdHex: String?
        get() = container.identityManager.identity.value?.peerID?.toHex()

    val lifecycleState: StateFlow<AppLifecycleState> = container.backgroundLifecycle.state

    val meshActive: StateFlow<Boolean> = container.foregroundService.isRunning

    /** Modo de tema seleccionado por el usuario (Sistema/Claro/Oscuro). */
    val themeMode: StateFlow<com.neomambi.meshchat.theme.ThemeMode> =
        container.themeController.mode

    fun setThemeMode(mode: com.neomambi.meshchat.theme.ThemeMode) {
        container.themeController.set(mode)
    }

    // ---- Relay por internet ----

    /** ¿El OS reporta ruta a internet utilizable? */
    val hasInternet: StateFlow<Boolean> = container.reachability.hasInternet

    /** Preferencia del usuario (Ajustes). */
    val relayEnabled: StateFlow<Boolean> = container.relayPreference.enabled

    /** Estado live del cliente relay (Connecting/Connected/Error...). */
    val relayState: StateFlow<com.neomambi.freedom.mesh.relay.RelayState> =
        container.relayClient.state

    /** Preferencia "Mostrar información avanzada" — activa info de debug en cada burbuja. */
    val showAdvancedInfo: StateFlow<Boolean> = container.advancedInfoPreference.enabled

    fun setShowAdvancedInfo(enabled: Boolean) {
        container.advancedInfoPreference.set(enabled)
    }

    /** Power-state del adaptador Bluetooth. Gating del toggle de mesh. */
    val hasBluetooth: StateFlow<Boolean> = container.bluetoothReachability.isOn

    fun setRelayEnabled(enabled: Boolean) {
        Logger.info("MeshStateVM", "setRelayEnabled($enabled) called — " +
            "current=${container.relayPreference.enabled.value}")
        if (container.relayPreference.enabled.value == enabled) {
            Logger.warn("MeshStateVM", "setRelayEnabled($enabled) ignored (already same value)")
            return
        }
        container.relayPreference.set(enabled)
        if (enabled) container.relayClient.start() else container.relayClient.stop()
    }

    val peers: StateFlow<Map<PeerID, PeerManager.KnownPeer>> = container.meshService.peers

    /**
     * Lista de chats unificada: la fuente de verdad es [ChatStore.conversations]
     * (persistente). Cada item se enriquece con `isOnline` derivado del map
     * vivo de peers — así un chat existente cambia de "online" a "offline" sin
     * desaparecer cuando el peer se va.
     */
    val chats: StateFlow<List<ChatListItemUiModel>> = combine(
        container.chatStore.conversations,
        container.meshService.peers,
        container.contactKeyStore.entries,
    ) { conversations, livePeers, contacts ->
        val livePeersByHex = livePeers.mapKeys { it.key.toHex() }
        val myHex = container.identityManager.identity.value?.peerID?.toHex()

        conversations.asSequence()
            .filter { it.peerIdHex != myHex }
            .map { conv ->
                val online = livePeersByHex[conv.peerIdHex]?.isDirectlyConnected == true
                val displayName = livePeersByHex[conv.peerIdHex]?.nickname?.takeIf { it.isNotBlank() }
                    ?: conv.nickname
                    ?: conv.peerIdHex.take(8)
                ChatListItemUiModel(
                    conversationId = conv.peerIdHex,
                    title = displayName,
                    lastMessage = conv.lastPreview.ifBlank { if (online) "En línea" else "Sin conexión" },
                    timestampLabel = "",
                    unreadCount = conv.unreadCount,
                    avatarSeed = conv.avatarSeed,
                    isOnline = online,
                    hasQueuedOutbox = conv.messages.any { it.isOutgoing && it.deliveryStatus == DeliveryStatus.QUEUED },
                    isVerified = contacts[conv.peerIdHex]?.isVerified == true,
                ) to conv.lastMessageAt
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .toList()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Eventos transitorios para snackbar de la home (perm denegados, etc). */
    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    /** Solicitudes de abrir la pantalla del scanner (con permiso cámara concedido). */
    private val _openScanner = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val openScanner: SharedFlow<Unit> = _openScanner.asSharedFlow()

    init {
        // Outbox flusher #1: cuando un peer pasa a estar directamente
        // conectado, reintentamos sus mensajes pendientes con una sesión
        // Noise fresca (handshake bajo demanda).
        //
        // Antes de flushear hacemos dos cosas críticas:
        //   (1) Reset de la sesión Noise local con el peer. Razón: si el
        //       peer estuvo offline mientras le mandábamos algo, nuestra
        //       sesión puede haber quedado en `isInitiating` (msg1 perdido)
        //       o `isEstablished` con claves desincronizadas (el peer hizo
        //       reset por toggle de mesh y nosotros no). Sin reset, el
        //       flusher siguiente vería `isHandshaking` o `isEstablished`,
        //       queue-pendingaría los payloads sin iniciar handshake nuevo,
        //       o los encriptaría con claves que el peer ya no tiene. El
        //       peer maneja correctamente nuestro msg1 nuevo aunque tenga
        //       sesión vieja (caso A de `handleNoiseHandshake`).
        //   (2) Downgrade FAILED→QUEUED. Cualquier mensaje que el timeout
        //       SENT→FAILED haya marcado mientras el peer estaba offline
        //       debe re-intentarse al volver — el usuario no debería tener
        //       que tocar "reenviar" manualmente.
        viewModelScope.launch {
            var previousOnline = emptySet<String>()
            container.meshService.peers.collect { livePeers ->
                val onlineNow = livePeers
                    .filterValues { it.isDirectlyConnected }
                    .keys
                    .map { it.toHex() }
                    .toSet()
                val newlyOnline = onlineNow - previousOnline
                previousOnline = onlineNow
                for (peerIdHex in newlyOnline) {
                    // Ya NO llamamos `resetSessionForRetry` aquí: con sesiones
                    // Noise preservadas a través de mesh toggle, la K1 sigue
                    // siendo válida cuando el peer reaparece. Si el peer hizo
                    // process-kill (sesión genuinamente perdida), su próximo
                    // sendPrivate va a mandar msg1, y `handleNoiseHandshake`
                    // detecta el caso vía `existing.isEstablished` y resetea
                    // automáticamente. Si los nonces se desync, el handler
                    // `decryptAndDispatch` recovery via Poly1305 mismatch.
                    downgradeFailedFor(peerIdHex)
                    flushOutboxFor(peerIdHex)
                }
            }
        }

        // Outbox sweep periódico: cada SWEEP_INTERVAL_MS recorre todas las
        // conversaciones con QUEUED y dispara flushOutboxFor si hay mesh.
        // Cubre el caso edge donde el peer nunca salió de nuestro catálogo
        // (entró y volvió dentro de los 20s de INACTIVITY_TIMEOUT) → la
        // transición offline→online no dispara → el flusher #1 no corre.
        // Con el sweep, mensajes en cola eventualmente se intentan reenviar
        // mientras tengamos transport, sin importar el camino exacto del
        // peer en el PeerManager.
        viewModelScope.launch {
            while (isActive) {
                delay(SWEEP_INTERVAL_MS)
                val hasAnyMesh = container.bleTransport.connectedLinks.value.isNotEmpty() ||
                    container.relayClient.state.value is com.neomambi.freedom.mesh.relay.RelayState.Connected
                if (!hasAnyMesh) continue
                val conversations = container.chatStore.conversations.value
                for (conv in conversations) {
                    val hasQueued = conv.messages.any {
                        it.isOutgoing && it.deliveryStatus == DeliveryStatus.QUEUED
                    }
                    if (hasQueued) {
                        flushOutboxFor(conv.peerIdHex)
                    }
                }
            }
        }

        // Outbox flusher #3: cuando el usuario apaga la mesh explícitamente
        // (toggle off → foregroundService.isRunning cae a false), re-encolamos
        // los SENT pendientes. Sin esto, un SENT al que nunca le llegó ACK
        // quedaría 30s en SENT y pasaría a FAILED, forzando retry manual.
        //
        // Antes hicimos esto en respuesta a "hasAnyMesh cae a false" — pero
        // disparaba en cada reconnect transient de BLE (el link al node se
        // re-establece cada 1–3 minutos en pruebas reales) y producía
        // re-envíos en ráfaga: 4–8 NOISE_ENCRYPTED por mensaje real. El
        // toggle explícito del usuario es la señal correcta de "ya no
        // va a llegar por este transport".
        viewModelScope.launch {
            var wasRunning = container.foregroundService.isRunning.value
            container.foregroundService.isRunning.collect { running ->
                if (!running && wasRunning) {
                    requeueAllSent()
                }
                wasRunning = running
            }
        }

        // Si el usuario apaga el Bluetooth mientras la mesh está corriendo,
        // los drivers BLE empiezan a fallar silenciosamente. Cerramos el
        // foreground service para evitar el estado "mesh activa pero sin
        // transporte" y notificamos. Cuando BT vuelve a estar encendido,
        // re-arrancamos la mesh automáticamente si la habíamos detenido
        // por este motivo — el usuario no debería tocar el toggle de mesh
        // sólo para recuperarse de un BT off transitorio (modo avión,
        // toggle accidental, etc).
        viewModelScope.launch {
            var weStoppedDueToBtOff = false
            container.bluetoothReachability.isOn.collect { on ->
                when {
                    !on && container.foregroundService.isRunning.value -> {
                        Logger.info("MeshStateVM", "BT off detected — stopping mesh")
                        container.foregroundService.stop()
                        weStoppedDueToBtOff = true
                        _snackbarEvents.tryEmit("Bluetooth apagado: mesh detenida.")
                    }
                    on && weStoppedDueToBtOff && !container.foregroundService.isRunning.value -> {
                        Logger.info("MeshStateVM", "BT on detected — restarting mesh (was auto-stopped)")
                        weStoppedDueToBtOff = false
                        container.foregroundService.start()
                        _snackbarEvents.tryEmit("Bluetooth restaurado: mesh activa.")
                    }
                }
            }
        }

        // Outbox flusher #2: cuando la mesh transita de "totalmente aislada"
        // (0 links) a "al menos un link arriba", drenamos TODOS los outboxes
        // pendientes. La idea: aunque el peer destino no esté direct-connected
        // todavía, el primer link disponible nos permite inyectar los paquetes
        // al mesh; el resto del routing lo hace la propia red (relay + TTL +
        // storeAndForward) hasta que el peer aparezca en algún hop.
        viewModelScope.launch {
            var hadAnyLink = container.bleTransport.connectedLinks.value.isNotEmpty()
            container.bleTransport.connectedLinks.collect { links ->
                val hasAny = links.isNotEmpty()
                if (hasAny && !hadAnyLink) {
                    val conversations = container.chatStore.conversations.value
                    for (conv in conversations) {
                        val hasQueued = conv.messages.any {
                            it.isOutgoing && it.deliveryStatus == DeliveryStatus.QUEUED
                        }
                        if (hasQueued) {
                            flushOutboxFor(conv.peerIdHex)
                        }
                    }
                }
                hadAnyLink = hasAny
            }
        }
    }

    /**
     * Baja a QUEUED los mensajes pendientes de una conversación cuando el
     * peer vuelve a estar visible. Incluye FAILED (delivery timeout) Y SENT
     * (puedo no haber sido ACK'd; podría haberse encriptado con claves
     * Noise viejas que el peer ya no tiene tras su restart).
     *
     * Por qué incluye SENT: si A mandó a B mientras B estaba apagado, los
     * bytes encriptados con la sesión K1 quedan cacheados en el node S&F.
     * Cuando B vuelve, su sesión es None → hace handshake nuevo (claves
     * K2) → el nodo drena los packets K1 → B falla decrypt silente. Con
     * este re-queue, A re-encripta con K2 al próximo flush y B los recibe.
     *
     * Sólo aplicamos a mensajes con `lastAttemptMs` > 3s atrás: evitamos
     * re-enviar el mensaje que el usuario acabó de tipear este mismo
     * segundo (que tiene chances de entregarse por su path original).
     *
     * Receptor dedupea por messageId — un eventual duplicado no es visible.
     */
    private fun downgradeFailedFor(peerIdHex: String) {
        val conv = container.chatStore.get(peerIdHex) ?: return
        var count = 0
        val now = Clock.nowMillis()
        val cutoff = now - 3_000L
        for (m in conv.messages) {
            if (!m.isOutgoing) continue
            val isUnAcked = m.deliveryStatus == DeliveryStatus.FAILED ||
                m.deliveryStatus == DeliveryStatus.SENT
            if (!isUnAcked) continue
            if (m.lastAttemptMs > cutoff) continue // muy reciente, dejar SENT
            container.chatStore.markResent(peerIdHex, m.id, now)
            count++
        }
        if (count > 0) {
            Logger.info("OutboxFlusher", "peer $peerIdHex reappeared — re-queued $count un-acked msg(s)")
        }
    }

    /**
     * Baja a QUEUED TODOS los mensajes outgoing en estado SENT a través de
     * todas las conversaciones. Lo invoca el observer cuando perdemos todos
     * los transports (BLE 0 + relay desconectado): los SENT pendientes ya
     * no van a recibir ACK por este transport, así que los re-encolamos
     * para que el flusher #2 los retome cuando vuelva a haber conectividad.
     * Receptor dedupea por messageId si llegaran a llegar duplicados.
     */
    private fun requeueAllSent() {
        val conversations = container.chatStore.conversations.value
        var total = 0
        for (conv in conversations) {
            for (m in conv.messages) {
                if (m.isOutgoing && m.deliveryStatus == DeliveryStatus.SENT) {
                    container.chatStore.updateMessageStatus(conv.peerIdHex, m.id, DeliveryStatus.QUEUED)
                    total++
                }
            }
        }
        if (total > 0) {
            Logger.info("OutboxFlusher", "all transports lost — requeued $total SENT message(s)")
        }
    }

    private suspend fun flushOutboxFor(peerIdHex: String) {
        val queued = container.chatStore.queuedOutboxFor(peerIdHex)
        if (queued.isEmpty()) return
        val peerId = runCatching { PeerID.fromHex(peerIdHex) }.getOrNull() ?: return
        Logger.info("OutboxFlusher", "flushing ${queued.size} queued msg(s) for $peerIdHex")

        // Si la sesión Noise no está aún establecida, dispara un primer mensaje
        // que arrancará el handshake (el payload quedará en `noise.pending`
        // y será drenado automáticamente al completarse el handshake). Después
        // esperamos hasta 10s a que la sesión esté lista. Si no establece en
        // ese tiempo, dejamos los mensajes en QUEUED — el próximo evento de
        // reconexión los volverá a intentar.
        val session = container.noiseSessions.getOrCreate(peerId)
        if (!session.isEstablished) {
            // Dispara el handshake enviando el primer mensaje. MeshService
            // detectará session.isNone y emitirá el NOISE_HANDSHAKE inicial.
            val first = queued.first()
            runCatching {
                if (first.attachment != null) {
                    val bytes = runCatching { container.fileSystem.read(first.attachment.localPath) }
                        .getOrElse { ByteArray(0) }
                    if (bytes.isNotEmpty()) {
                        container.meshService.sendFile(
                            to = peerId,
                            fileName = first.attachment.fileName,
                            mimeType = first.attachment.mimeType,
                            content = bytes,
                            messageId = first.id,
                        )
                    }
                } else {
                    container.meshService.sendPrivate(
                        to = peerId,
                        content = first.content,
                        messageId = first.id,
                        originalTimestampMs = first.timestampMs,
                    )
                }
            }.onFailure { Logger.warn("OutboxFlusher", "handshake trigger failed: ${it.message}") }

            // Espera el handshake — hasta 10s.
            var waited = 0L
            while (!session.isEstablished && waited < HANDSHAKE_WAIT_MS) {
                delay(250)
                waited += 250
            }
            if (!session.isEstablished) {
                Logger.warn("OutboxFlusher", "noise session not established for $peerIdHex; will retry on next reconnect")
                return
            }
            // El primero ya está en `noise.pending` y será drenado al
            // establecerse; lo marcamos SENT y seguimos con el resto.
            container.chatStore.updateMessageStatus(peerIdHex, first.id, DeliveryStatus.SENT)
        }

        // Sesión establecida: enviamos cada mensaje y los marcamos SENT
        // solamente si `sendPrivate` no lanza (= cifró y emitió por el wire).
        val remaining = container.chatStore.queuedOutboxFor(peerIdHex)
        for (msg in remaining) {
            runCatching {
                if (msg.attachment != null) {
                    val bytes = runCatching { container.fileSystem.read(msg.attachment.localPath) }
                        .getOrElse { ByteArray(0) }
                    if (bytes.isNotEmpty()) {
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
                        originalTimestampMs = msg.timestampMs,
                    )
                }
            }.onSuccess {
                container.chatStore.updateMessageStatus(peerIdHex, msg.id, DeliveryStatus.SENT)
            }.onFailure {
                Logger.warn("OutboxFlusher", "retry failed for ${msg.id}: ${it.message}")
            }
        }
    }

    fun setNickname(value: String) {
        container.identityManager.setNickname(value)
    }

    /**
     * Solicita BLUETOOTH (y NOTIFICACIONES en Android 13+) antes de arrancar
     * el foreground service. Sin BLUETOOTH_CONNECT/SCAN/ADVERTISE concedidos,
     * Android 14+ rechaza `startForeground` para tipo `connectedDevice` con
     * `ForegroundServiceStartNotAllowedException`.
     */
    fun startMesh() {
        viewModelScope.launch {
            // Gate de power-state: si el adaptador BT está apagado, ningún scan
            // ni advertise va a funcionar. Evitamos arrancar el foreground service
            // sólo para que falle silenciosamente — guiamos al usuario.
            if (!container.bluetoothReachability.isOn.value) {
                _snackbarEvents.tryEmit("Enciende el Bluetooth para activar la mesh.")
                return@launch
            }
            val needed = setOf(PermissionGroup.BLUETOOTH, PermissionGroup.NOTIFICATIONS)
            val result = container.permissions.requestAll(needed)
            val btStatus = result[PermissionGroup.BLUETOOTH]?.status
            if (btStatus != PermissionStatus.GRANTED) {
                _snackbarEvents.tryEmit(
                    "Concede el permiso de Bluetooth para activar la mesh."
                )
                return@launch
            }
            container.foregroundService.start()
        }
    }

    fun stopMesh() {
        container.foregroundService.stop()
    }

    fun resetIdentity() {
        viewModelScope.launch {
            val outcome = container.resetIdentity()
            _snackbarEvents.tryEmit(
                if (outcome.isComplete) {
                    "Identidad reiniciada: se borraron tus claves, conversaciones y contactos."
                } else {
                    "El reinicio no se completó (${outcome.failedStages.joinToString()}). Vuelve a intentarlo."
                },
            )
        }
    }

    /**
     * Construye el payload del QR de identidad. Devuelve `null` si la identidad
     * aún no se ha inicializado (caso edge en el primer arranque).
     */
    fun buildShareUrl(): String? {
        val id = container.identityManager.identity.value ?: return null
        return ContactShareUrl(
            peerIdHex = id.peerID.toHex(),
            fingerprintHex = id.fingerprint,
            nickname = container.identityManager.nickname.value,
            // Incluimos las claves para que el receptor pueda enviar por
            // relay sin necesidad de un encuentro BLE previo.
            noisePublicKeyHex = container.identityManager.noisePublicKeyOrNull()?.toHexString(),
            signingPublicKeyHex = container.identityManager.signingPublicKeyOrNull()?.toHexString(),
        ).encode()
    }

    /** Solicita permiso de cámara y, si se concede, emite [openScanner]. */
    fun requestOpenScanner() {
        viewModelScope.launch {
            val res = container.permissions.requestAll(setOf(PermissionGroup.CAMERA))
            val status = res[PermissionGroup.CAMERA]?.status
            if (status == PermissionStatus.GRANTED) {
                _openScanner.tryEmit(Unit)
            } else {
                _snackbarEvents.tryEmit("Concede el permiso de cámara para escanear.")
            }
        }
    }

    /**
     * Procesa el contenido crudo de un QR escaneado.
     * Solo soportamos `neomambi://contact?...` (tarjeta de contacto 1:1).
     */
    fun handleScannedQr(raw: String) {
        val contact = ContactShareUrl.parse(raw)
        if (contact == null) {
            _snackbarEvents.tryEmit("Código no reconocido. Asegúrate de escanear un QR de Neo Mambi.")
            return
        }
        val name = contact.nickname.ifBlank { contact.peerIdHex.take(8) }
        // Persistimos las claves para que el relay pueda enviarles aunque
        // nunca nos hayamos encontrado por BLE. Es el path crítico para
        // "QR-only, internet-only" sin Bluetooth.
        //
        // Escaneamos cara-a-cara → marcamos como verificado.
        container.contactKeyStore.upsert(
            peerIdHex = contact.peerIdHex,
            noisePublicKeyHex = contact.noisePublicKeyHex,
            signingPublicKeyHex = contact.signingPublicKeyHex,
            nickname = contact.nickname.ifBlank { null },
            nowMs = Clock.nowMillis(),
            verifiedNow = true,
        )
        // También sembramos PeerManager para que `MeshService.sendNoisePayloadTo`
        // sepa contra qué clave Noise hacer handshake si el contacto aparece
        // por BLE más adelante (o si ya está al otro lado del relay).
        runCatching {
            val peerId = PeerID.fromHex(contact.peerIdHex)
            val noisePub = contact.noisePublicKeyHex?.hexToByteArray()
            val signPub = contact.signingPublicKeyHex?.hexToByteArray()
            if (noisePub != null && signPub != null) {
                container.peerManager.observeAnnounce(
                    peerId = peerId,
                    nickname = contact.nickname.ifBlank { "" },
                    noisePublicKey = noisePub,
                    signingPublicKey = signPub,
                    linkId = null,
                    // El QR se escaneó presencialmente: es la fuente de verdad
                    // más fuerte que tenemos y reemplaza cualquier clave que
                    // hubiéramos fijado desde un ANNOUNCE de la red.
                    trusted = true,
                )
            }
        }
        _snackbarEvents.tryEmit("Contacto verificado: $name")
    }

    // -------- Grupos (eliminado) --------
    // Feature removida: el modelo de fan-out per-peer no escala sobre BLE mesh
    // (cifrado Noise individual por miembro + sin retx a nivel de paquete).
    // Para reintroducirla haría falta group key + broadcast cifrado + ACK/retx.
    // Por ahora la app es solo 1:1.
    // -------- Perfil del peer --------

    /**
     * Construye el modelo de UI para el perfil. Combina la fila persistida
     * (nickname guardado, message count) con el snapshot live del peerManager
     * (online status, noise public key).
     */
    fun buildPeerProfile(peerIdHex: String): PeerProfileUiModel? {
        val live = container.meshService.peers.value.entries
            .firstOrNull { it.key.toHex() == peerIdHex }?.value
        val conv = container.chatStore.get(peerIdHex)
        val displayName = (live?.nickname?.takeIf { it.isNotBlank() })
            ?: conv?.nickname
            ?: peerIdHex.take(8)
        return PeerProfileUiModel(
            peerIdHex = peerIdHex,
            displayName = displayName,
            nickname = conv?.nickname ?: live?.nickname,
            // El fingerprint canónico es SHA-256(noisePublicKey). Si no
            // tenemos la clave (peer nunca conectado direct) no podemos
            // calcularlo — mostramos "—".
            fingerprintHex = live?.noisePublicKey?.let {
                com.neomambi.freedom.mesh.crypto.PrimitivesProvider.sha256(it).toHexString()
            },
            noisePublicKeyHex = live?.noisePublicKey?.toHexString(),
            isOnline = live?.isDirectlyConnected == true,
            isVerified = container.contactKeyStore.isVerified(peerIdHex),
            firstSeenLabel = live?.firstSeenMs?.let { formatDateTime(it) },
            lastSeenLabel = live?.lastSeenMs?.let { formatDateTime(it) },
            messageCount = conv?.messages?.size ?: 0,
            unreadCount = conv?.unreadCount ?: 0,
        )
    }

    fun deleteConversation(peerIdHex: String) {
        container.chatStore.delete(peerIdHex)
    }

    // -------- Stats --------

    val stats: StateFlow<StatsUiModel> = combine(
        container.statsStore.stats,
        container.meshService.peers,
        container.chatStore.conversations,
        container.bleTransport.connectedLinks,
    ) { e, peersMap, conversations, bleLinks ->
        val connectedNow = peersMap.values.count { it.isDirectlyConnected }
        val perPeer = buildPerPeerStats(conversations, peersMap)
        if (e == null) emptyStats().copy(
            currentlyConnectedCount = connectedNow,
            bleLinkCount = bleLinks.size,
            perPeerStats = perPeer,
        )
        else StatsUiModel(
            packetsReceived = e.packetsReceived,
            packetsSent = e.packetsSent,
            bytesReceived = formatBytes(e.bytesReceived),
            bytesSent = formatBytes(e.bytesSent),
            messagesDecrypted = e.messagesDecrypted,
            peersSeenLifetime = e.peersSeenLifetime,
            sessionDuration = formatDuration(Clock.nowMillis() - e.sessionStartedAtMs),
            currentlyConnectedCount = connectedNow,
            bleLinkCount = bleLinks.size,
            perPeerStats = perPeer,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyStats())

    private fun buildPerPeerStats(
        conversations: List<com.neomambi.meshchat.data.StoredConversation>,
        peersMap: Map<PeerID, com.neomambi.freedom.mesh.core.PeerManager.KnownPeer>,
    ): List<com.neomambi.meshchat.ui.stats.PeerMessageStats> {
        if (conversations.isEmpty()) return emptyList()
        val byHex = peersMap.mapKeys { it.key.toHex() }
        return conversations
            .mapNotNull { conv ->
                val outgoing = conv.messages.filter { it.isOutgoing }
                if (outgoing.isEmpty()) return@mapNotNull null
                val delivered = outgoing.count {
                    it.deliveryStatus == DeliveryStatus.DELIVERED ||
                        it.deliveryStatus == DeliveryStatus.READ
                }
                val queued = outgoing.count { it.deliveryStatus == DeliveryStatus.QUEUED }
                val nickname = byHex[conv.peerIdHex]?.nickname?.takeIf { it.isNotBlank() }
                    ?: conv.nickname?.takeIf { it.isNotBlank() }
                    ?: conv.peerIdHex.take(8)
                com.neomambi.meshchat.ui.stats.PeerMessageStats(
                    peerIdHex = conv.peerIdHex,
                    nickname = nickname,
                    sentCount = outgoing.size,
                    deliveredCount = delivered,
                    queuedCount = queued,
                    isCurrentlyConnected = byHex[conv.peerIdHex]?.isDirectlyConnected == true,
                )
            }
            .sortedByDescending { it.sentCount }
    }

    fun resetStats() {
        container.statsStore.reset()
    }

    private fun emptyStats() = StatsUiModel(0, 0, "0 B", "0 B", 0, 0, "—")

    private fun formatBytes(b: Long): String = when {
        b < 1024 -> "$b B"
        b < 1024 * 1024 -> "${b / 1024} KB"
        b < 1024L * 1024L * 1024L -> "${b / (1024 * 1024)} MB"
        else -> "${b / (1024L * 1024L * 1024L)} GB"
    }

    private fun formatDuration(ms: Long): String {
        if (ms < 0) return "—"
        val s = ms / 1000
        val days = s / 86400
        val h = (s % 86400) / 3600
        val m = (s % 3600) / 60
        return buildString {
            if (days > 0) append("${days}d ")
            if (h > 0 || days > 0) append("${h}h ")
            append("${m}m")
        }
    }

    private fun formatDateTime(ms: Long): String {
        val instant = Instant.fromEpochMilliseconds(ms)
        val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        val mm = local.monthNumber.toString().padStart(2, '0')
        val dd = local.dayOfMonth.toString().padStart(2, '0')
        val hh = local.hour.toString().padStart(2, '0')
        val mi = local.minute.toString().padStart(2, '0')
        return "${local.year}-$mm-$dd $hh:$mi"
    }

    companion object {
        private const val HANDSHAKE_WAIT_MS = 10_000L
        /** Intervalo del sweep periódico de QUEUED messages — re-intentos automáticos. */
        private const val SWEEP_INTERVAL_MS = 30_000L
    }
}
