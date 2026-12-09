// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import com.neomambi.freedom.mesh.ble.BleCentralDriver
import com.neomambi.freedom.mesh.ble.BleDriverFactory
import com.neomambi.freedom.mesh.ble.BlePeripheralDriver
import com.neomambi.freedom.mesh.ble.CompositeBleTransport
import com.neomambi.freedom.mesh.crypto.PrimitivesProvider
import com.neomambi.freedom.mesh.crypto.noise.NoiseSessionManager
import com.neomambi.meshchat.data.ChatStore
import com.neomambi.meshchat.data.ContactKeyStore
import com.neomambi.meshchat.data.IdentityMigration
import com.neomambi.meshchat.data.MessageIngestor
import com.neomambi.meshchat.data.StatsStore
import com.neomambi.meshchat.data.db.AppDatabase
import com.neomambi.meshchat.data.db.buildAppDatabase
import com.neomambi.freedom.mesh.identity.IdentityManager
import com.neomambi.freedom.mesh.identity.IdentityReset
import com.neomambi.freedom.mesh.identity.IdentityResetOutcome
import com.neomambi.freedom.mesh.core.MeshService
import com.neomambi.freedom.mesh.core.MessageDeduplicator
import com.neomambi.freedom.mesh.core.PeerManager
import com.neomambi.freedom.mesh.core.RecentPacketStore
import com.neomambi.freedom.mesh.core.RelayPolicy
import com.neomambi.freedom.mesh.core.StoreAndForwardCache
import com.neomambi.meshchat.platform.AudioPlayer
import com.neomambi.meshchat.platform.AudioRecorder
import com.neomambi.meshchat.platform.BackgroundLifecycle
import com.neomambi.meshchat.platform.BackgroundLifecycleFactory
import com.neomambi.freedom.mesh.platform.Clock
import com.neomambi.freedom.mesh.platform.FileSystemAccess
import com.neomambi.meshchat.platform.ForegroundServiceController
import com.neomambi.meshchat.platform.ForegroundServiceControllerFactory
import com.neomambi.meshchat.platform.ImageScaler
import com.neomambi.meshchat.platform.MediaFactory
import com.neomambi.freedom.mesh.platform.NetworkReachability
import com.neomambi.freedom.mesh.platform.NetworkReachabilityFactory
import com.neomambi.meshchat.platform.PermissionsController
import com.neomambi.meshchat.platform.PermissionsControllerFactory
import com.neomambi.freedom.mesh.platform.SecureStorage
import com.neomambi.freedom.mesh.platform.SecureStorageFactory
import com.neomambi.freedom.mesh.protocol.FragmentManager
import com.neomambi.freedom.mesh.relay.FingerprintResolver
import com.neomambi.freedom.mesh.util.hexToByteArray
import com.neomambi.freedom.mesh.relay.RelayClient
import com.neomambi.freedom.mesh.relay.RelayConfig
import com.neomambi.meshchat.relay.RelayPreference
import com.neomambi.freedom.mesh.relay.RelayTransportAdapter
import com.neomambi.meshchat.theme.ThemeController
import com.neomambi.freedom.mesh.transport.CompositeMeshTransport
import com.neomambi.freedom.mesh.transport.Transport
import com.neomambi.freedom.mesh.util.toHexString
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.WebSockets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.launch

/**
 * Contenedor de dependencias de la app — DI manual sin frameworks.
 * Se construye una vez en cada plataforma (AndroidApp / MainViewController) y
 * se mantiene durante toda la vida del proceso.
 */
class AppContainer {

    val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val secureStorage: SecureStorage by lazy { SecureStorageFactory(SECURE_STORAGE_NAMESPACE).create() }

    val settings: Settings by lazy { Settings() }

    /** Modo de tema (Sistema/Claro/Oscuro) persistido en SettingStorage. */
    val themeController: ThemeController by lazy { ThemeController() }

    /** Base de datos Room compartida (Android + iOS, vía BundledSQLiteDriver). */
    val appDatabase: AppDatabase by lazy { buildAppDatabase() }

    /** Persistencia local de chats (historial + outbox). Sobrevive a reinicios. */
    val chatStore: ChatStore by lazy { ChatStore(appDatabase.chatDao(), scope) }

    /** Contadores agregados de mesh (paquetes relayed, recibidos, enviados, etc). */
    val statsStore: StatsStore by lazy { StatsStore(appDatabase.statsDao(), scope) }

    /**
     * Catálogo persistente de claves públicas conocidas. Lo nutren los
     * ANNOUNCEs BLE, los QR de contacto y los QR de invite. Es la fuente
     * que el relay consulta para resolver `peer_id → fingerprint`.
     */
    val contactKeyStore: ContactKeyStore by lazy { ContactKeyStore() }

    val identityManager: IdentityManager by lazy {
        IdentityManager(secureStorage, settings).also { it.initialize() }
    }

    /**
     * Re-indexa conversaciones y contactos cuando el PeerID pasa a derivarse de
     * la clave pública Noise. Se ejecuta una sola vez, en [init].
     */
    val identityMigration: IdentityMigration by lazy {
        IdentityMigration(contactKeyStore, appDatabase.chatDao())
    }

    val permissions: PermissionsController by lazy { PermissionsControllerFactory().create() }

    val backgroundLifecycle: BackgroundLifecycle by lazy { BackgroundLifecycleFactory().create() }

    val foregroundService: ForegroundServiceController by lazy { ForegroundServiceControllerFactory().create() }

    val bleCentral: BleCentralDriver by lazy { BleDriverFactory().createCentral() }
    val blePeripheral: BlePeripheralDriver by lazy { BleDriverFactory().createPeripheral() }

    val bleTransport: CompositeBleTransport by lazy {
        CompositeBleTransport(bleCentral, blePeripheral, scope)
    }

    // ---- Relay por internet ----

    val reachability: NetworkReachability by lazy {
        NetworkReachabilityFactory().create().also { it.start() }
    }

    /** Power-state del adaptador Bluetooth (no permisos, sólo on/off del sistema). */
    val bluetoothReachability: com.neomambi.meshchat.platform.BluetoothReachability by lazy {
        com.neomambi.meshchat.platform.BluetoothReachabilityFactory().create().also { it.start() }
    }

    val relayPreference: RelayPreference by lazy { RelayPreference() }

    /** Preferencia "Mostrar información avanzada" — activa los modales de debug por mensaje. */
    val advancedInfoPreference: com.neomambi.meshchat.settings.AdvancedInfoPreference by lazy {
        com.neomambi.meshchat.settings.AdvancedInfoPreference()
    }


    /**
     * Gestor de notificaciones locales para mensajes entrantes mientras la
     * app está en background. Sólo se levanta una notificación agregada por
     * sender; el cuerpo nunca incluye el texto del mensaje (sólo el nick).
     */
    val messageNotifications: com.neomambi.meshchat.notifications.MessageNotificationManager by lazy {
        com.neomambi.meshchat.notifications.MessageNotificationManager(
            backgroundLifecycle = backgroundLifecycle,
            scope = scope,
        )
    }

    /** HttpClient compartido por la app. WebSockets habilitado para el relay. */
    val httpClient: HttpClient by lazy {
        HttpClient {
            install(WebSockets)
        }
    }

    val relayConfig: RelayConfig by lazy { RelayConfig(host = RELAY_HOST) }

    val relayClient: RelayClient by lazy {
        RelayClient(
            config = relayConfig,
            httpClient = httpClient,
            reachability = reachability,
            signingSeedProvider = { identityManager.identity.value?.signingPrivateSeed },
            signingPubProvider = { identityManager.signingPublicKeyOrNull() },
            scope = scope,
        )
    }

    /**
     * Adaptador del relay como `Transport`. Resuelve fingerprint para cada
     * `recipientID` usando el `PeerManager` (las announces traen
     * signingPublicKey) — si no se conoce el peer, no se envía por relay.
     */
    val relayTransport: RelayTransportAdapter by lazy {
        RelayTransportAdapter(
            client = relayClient,
            resolver = FingerprintResolver { peerIdBytes ->
                val peerId = com.neomambi.freedom.mesh.domain.PeerID(peerIdBytes)
                val peerHex = peerId.toHex()
                // 1) PeerManager (announces BLE en vivo)
                val inPeerManager = peerManager.peers.value[peerId]?.signingPublicKey
                if (inPeerManager != null) {
                    return@FingerprintResolver RelayTransportAdapter.fingerprintOf(inPeerManager)
                }
                // 2) ContactKeyStore (QR de contacto + announces persistidos)
                val inContacts = contactKeyStore.get(peerHex)?.signingPublicKeyHex
                if (inContacts != null) {
                    runCatching { inContacts.hexToByteArray() }.getOrNull()?.let {
                        return@FingerprintResolver RelayTransportAdapter.fingerprintOf(it)
                    }
                }
                // Sin clave en ningún lado — log explícito para diagnóstico.
                com.neomambi.freedom.mesh.platform.Logger.warn(
                    "RelayResolver",
                    "relay forward dropped: recipient=$peerHex " +
                        "inPeerManager=${peerManager.peers.value.containsKey(peerId)} " +
                        "inContactStore=${contactKeyStore.get(peerHex) != null}",
                )
                null
            },
            scope = scope,
        )
    }

    /**
     * Transport efectivo que ve el MeshService. Es la unión BLE + Relay.
     * Cualquier paquete que entra por uno puede salir por el otro
     * (bridging mesh↔internet). El MeshService.dedup evita bucles.
     */
    val meshTransport: Transport by lazy {
        CompositeMeshTransport(listOf(bleTransport, relayTransport), scope)
    }

    private val mediaFactory by lazy { MediaFactory() }
    val audioRecorder: AudioRecorder by lazy { mediaFactory.audioRecorder() }
    val audioPlayer: AudioPlayer by lazy { mediaFactory.audioPlayer() }
    val imageScaler: ImageScaler by lazy { mediaFactory.imageScaler() }
    val fileSystem: FileSystemAccess by lazy { mediaFactory.fileSystem() }

    // -------- Mesh stack --------

    val deduplicator by lazy { MessageDeduplicator() }
    val recentPackets by lazy { RecentPacketStore() }
    val peerManager by lazy { PeerManager(nowMs = { Clock.nowMillis() }) }
    val relayPolicy by lazy { RelayPolicy() }
    val fragmentManager: FragmentManager by lazy { FragmentManager(now = { Clock.nowMillis() }) }
    val storeAndForward: StoreAndForwardCache by lazy { StoreAndForwardCache(now = { Clock.nowMillis() }) }
    val noiseSessions: NoiseSessionManager by lazy {
        NoiseSessionManager {
            identityManager.noiseStaticKeyPairOrNull()
                ?: error("Noise KeyPair unavailable on this platform")
        }
    }

    val meshService: MeshService by lazy {
        val id = identityManager.identity.value
            ?: error("Identity not initialized")
        MeshService(
            transport = meshTransport,
            deduplicator = deduplicator,
            recentPackets = recentPackets,
            peerManager = peerManager,
            relayPolicy = relayPolicy,
            noiseSessions = noiseSessions,
            fragmentManager = fragmentManager,
            storeAndForward = storeAndForward,
            fileSystem = fileSystem,
            nowMs = { Clock.nowMillis() },
            scope = scope,
            myPeerId = id.peerID,
            myNickname = { identityManager.nickname.value },
            fallbackNickname = "Anónimo",
            myNoisePublicKey = identityManager.noisePublicKeyOrNull()
                ?: ByteArray(32), // harmless fallback; peers cannot start Noise with us
            mySigningPublicKey = identityManager.signingPublicKeyOrNull()
                ?: ByteArray(32),
            mySigningPrivateSeed = { identityManager.identity.value?.signingPrivateSeed },
            myNoiseStaticKeyPair = { identityManager.noiseStaticKeyPairOrNull() },
            randomUuid = { PrimitivesProvider.secureRandom(16).toHexString() },
            statsBumper = object : com.neomambi.freedom.mesh.core.StatsBumper {
                override fun packetRelayed(byteCount: Int) = statsStore.onPacketRelayed(byteCount)
                override fun packetReceived(byteCount: Int) = statsStore.onPacketReceived(byteCount)
                override fun packetSent(byteCount: Int) = statsStore.onPacketSent(byteCount)
                override fun messageDecrypted() = statsStore.onMessageDecrypted()
                override fun peerSeen() = statsStore.onPeerSeen()
            },
        )
    }

    /**
     * Ingestor global de mensajes entrantes. Arranca en `init()` y persiste
     * cualquier privado recibido en [chatStore], aunque el usuario aún no haya
     * abierto la conversación.
     */
    val messageIngestor: MessageIngestor by lazy {
        MessageIngestor(meshService, chatStore, identityManager, messageNotifications, scope)
    }

    /**
     * Reinicio de identidad ("Reiniciar mi identidad" en Ajustes): genera claves
     * nuevas y borra lo que la pantalla promete borrar —conversaciones,
     * adjuntos, contactos— más lo que queda en memoria ligado a la identidad
     * vieja. Cada etapa confirma su borrado y el resultado dice cuáles no lo
     * hicieron (ver [IdentityReset]).
     *
     * El [MeshService] no se recrea: pasa a emitir con la identidad nueva vía
     * [MeshService.rebindIdentity]. Antes seguía anunciando el PeerID y la clave
     * Noise viejos hasta reiniciar la app, mientras los handshakes ya usaban la
     * clave nueva, y los mensajes privados no llegaban a establecerse.
     */
    suspend fun resetIdentity(): IdentityResetOutcome {
        foregroundService.stop()
        // El LEAVE se firma con la semilla que haya en ese momento: tiene que
        // salir antes de borrar las claves viejas.
        runCatching { meshService.announceLeave() }
        // La sesión del relay está autenticada con la clave de firma vieja: se
        // cierra y se espera a que termine antes de volver a abrirla al final
        // (stop() es asíncrono y un start() inmediato se cruzaría con él).
        val relayWasEnabled = relayPreference.enabled.value
        relayClient.stop()
        withTimeoutOrNull(5_000L) {
            relayClient.state.first { it is com.neomambi.freedom.mesh.relay.RelayState.Disabled }
        }
        val attachmentPaths = chatStore.conversations.value
            .flatMap { conv -> conv.messages.mapNotNull { it.attachment?.localPath } }
            .filter { it.isNotBlank() }
            .distinct()
        val outcome = IdentityReset(
            listOf(
                IdentityReset.Stage("conversaciones") { chatStore.wipeAll() },
                IdentityReset.Stage("adjuntos") {
                    var all = true
                    for (path in attachmentPaths) {
                        runCatching { if (fileSystem.exists(path)) fileSystem.delete(path) }
                        if (runCatching { fileSystem.exists(path) }.getOrDefault(true)) all = false
                    }
                    all
                },
                // Antes que los contactos: el catálogo se copia a ContactKeyStore
                // con cada cambio y los volvería a escribir.
                IdentityReset.Stage("peers") {
                    peerManager.clear()
                    noiseSessions.clear()
                    recentPackets.clear()
                    peerManager.peers.value.isEmpty() && noiseSessions.size == 0
                },
                IdentityReset.Stage("contactos") { contactKeyStore.clear() },
                IdentityReset.Stage("notificaciones") {
                    messageNotifications.clearAll()
                    true
                },
                IdentityReset.Stage("borradores") {
                    com.neomambi.meshchat.ui.chat.ComposerDrafts.clear()
                    true
                },
                IdentityReset.Stage("identidad") {
                    val old = identityManager.identity.value?.peerID
                    val cleared = identityManager.reset()
                    val fresh = identityManager.initialize()
                    val noisePub = identityManager.noisePublicKeyOrNull()
                    val signingPub = identityManager.signingPublicKeyOrNull()
                    if (noisePub != null && signingPub != null) {
                        meshService.rebindIdentity(fresh.peerID, noisePub, signingPub)
                    }
                    cleared && fresh.peerID != old && noisePub != null && signingPub != null
                },
            ),
        ).run()
        if (relayWasEnabled) relayClient.start()
        return outcome
    }

    companion object {
        private var instance: AppContainer? = null

        /**
         * Llamado una sola vez desde la plataforma (Application.onCreate en
         * Android, MainViewController en iOS). No es thread-safe por diseño:
         * el contrato es invocarlo en el thread principal antes de cualquier
         * otra cosa.
         */
        fun init(): AppContainer =
            instance ?: AppContainer().also {
                instance = it
                // Los ingestores globales tienen que estar escuchando desde el
                // arranque, no on-demand, para no perderse mensajes/eventos
                // que llegan antes de que la UI esté preparada.
                it.messageIngestor.start()
                // Re-indexación de PeerIDs (derivación clave privada → pública).
                // No bloquea el arranque de la mesh: `ChatDao.rekeyConversation`
                // fusiona si el peer ya reanunció con su ID nuevo, así que los
                // dos órdenes posibles convergen al mismo resultado.
                it.scope.launch {
                    runCatching { it.identityMigration.runIfNeeded() }
                        .onFailure { e ->
                            com.neomambi.freedom.mesh.platform.Logger.warn(
                                "AppContainer",
                                "migración de PeerID falló: ${e.message}",
                            )
                        }
                }
                // Tocar `meshTransport` para registrar el RelayTransportAdapter
                // como sumidero del relayClient.incoming, aunque el relay esté
                // apagado al inicio (la pre-suscripción evita perder frames
                // que pudieran emitirse en el primer instante tras activar).
                it.meshTransport
                // CRÍTICO: arrancar MeshService aquí (no atado al ForegroundService
                // de BLE). El MeshService debe estar corriendo siempre que la app
                // viva para procesar TransportFrames entrantes — tanto los BLE
                // (cuando el FG service esté encendido) como los del relay (que
                // pueden llegar sin BLE alguno). Si lo dejamos sólo en
                // `MeshForegroundService`, los DELIVER del relay llegan al
                // RelayClient pero nadie los suscribe en `transport.incoming` y
                // los handshakes Noise nunca completan.
                it.meshService.start()
                // Mirror announces BLE → ContactKeyStore. Así el catálogo
                // persistente se nutre automáticamente además de los QR.
                it.scope.launch {
                    it.peerManager.peers.collect { peers ->
                        val now = Clock.nowMillis()
                        for ((pid, kp) in peers) {
                            it.contactKeyStore.upsert(
                                peerIdHex = pid.toHex(),
                                noisePublicKeyHex = kp.noisePublicKey?.toHexString(),
                                signingPublicKeyHex = kp.signingPublicKey?.toHexString(),
                                nickname = kp.nickname,
                                nowMs = now,
                            )
                        }
                    }
                }
                // Si la preferencia de relay está activa (default), arrancar.
                if (it.relayPreference.enabled.value && !ScreenshotMode.enabled) it.relayClient.start()
                // Listener global de taps en notificaciones — enruta al
                // manager, que decide qué peer abrir según el payload.
                if (!ScreenshotMode.enabled) com.mmk.kmpnotifier.KMPNotifier.addListener(
                    object : com.mmk.kmpnotifier.KMPNotifier.Listener {
                        override fun onNotificationClicked(
                            data: com.mmk.kmpnotifier.notification.PayloadData,
                        ) {
                            it.messageNotifications.onNotificationTapped(data)
                        }
                    },
                )
            }

        val current: AppContainer
            get() = instance ?: error("AppContainer not initialized. Call AppContainer.init() first.")
    }
}
