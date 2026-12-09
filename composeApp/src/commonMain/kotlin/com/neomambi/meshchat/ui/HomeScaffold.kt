// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neomambi.meshchat.AppContainer
import com.neomambi.meshchat.ScreenshotMode
import com.neomambi.freedom.mesh.domain.PeerID
import com.neomambi.meshchat.storage.SettingKey
import com.neomambi.meshchat.storage.SettingStorage
import com.neomambi.meshchat.ui.adaptive.LocalWindowLayout
import com.neomambi.meshchat.ui.adaptive.WindowWidthClass
import com.neomambi.meshchat.ui.chat.ChatListScreen
import com.neomambi.meshchat.ui.chat.ChatScreen
import com.neomambi.meshchat.ui.components.EmptyState
import com.neomambi.meshchat.ui.design.HomeBottomBar
import com.neomambi.meshchat.ui.design.HomeRail
import com.neomambi.meshchat.ui.design.HomeTab
import com.neomambi.meshchat.ui.design.LocalRailMode
import com.neomambi.meshchat.ui.design.NmIconButton
import com.neomambi.meshchat.ui.design.NmTopBar
import com.neomambi.meshchat.ui.design.RailTotalWidth
import com.neomambi.meshchat.ui.design.centeredContent
import com.neomambi.meshchat.ui.design.hairlineColor
import com.neomambi.meshchat.ui.help.HelpArticleScreen
import com.neomambi.meshchat.ui.help.HelpScreen
import com.neomambi.meshchat.ui.icons.Bluetooth
import com.neomambi.meshchat.ui.icons.Chat
import com.neomambi.meshchat.ui.icons.Help
import com.neomambi.meshchat.ui.icons.NmIcons
import com.neomambi.meshchat.ui.icons.WifiOff
import com.neomambi.meshchat.ui.onboarding.OnboardingModal
import com.neomambi.meshchat.ui.peers.PeerUiModel
import com.neomambi.meshchat.ui.peers.PeersScreen
import com.neomambi.meshchat.ui.peers.SignalStrength
import com.neomambi.meshchat.ui.profile.PeerProfileScreen
import com.neomambi.meshchat.ui.qr.QrScanScreen
import com.neomambi.meshchat.ui.qr.QrShareSheet
import com.neomambi.meshchat.ui.settings.SettingsScreen
import com.neomambi.meshchat.ui.stats.StatsScreen
import com.neomambi.meshchat.viewmodel.ChatConversationViewModel
import com.neomambi.meshchat.viewmodel.MeshStateViewModel
import neomambimeshchat.composeapp.generated.resources.Res
import neomambimeshchat.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.painterResource

/**
 * Navegación raíz: Home con sus pestañas y, encima, la conversación abierta, el perfil, las
 * estadísticas o la ayuda.
 *
 * En el móvil las pestañas van en la barra inferior acoplada de Neo Mambí y la conversación ocupa
 * toda la pantalla. En tablet, iPad y plegable abierto las pestañas pasan a un riel lateral y, con
 * ancho suficiente (o con la bisagra vertical partiendo la pantalla), la lista de chats y la
 * conversación van lado a lado; con bisagra, cada una en su mitad.
 */
@Composable
fun HomeScaffold(viewModel: MeshStateViewModel) {
    var activePeer by remember {
        mutableStateOf(if (ScreenshotMode.enabled && ScreenshotMode.screen == "chat") ScreenshotMode.martaId else null)
    }
    var profilePeerHex by remember { mutableStateOf<String?>(null) }
    var showStats by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var helpSectionId by remember { mutableStateOf<String?>(null) }
    var showScanner by remember { mutableStateOf(false) }
    // Se sube aquí para que sobreviva a las pantallas que se montan encima: sin esto, abrir
    // Stats desde Ajustes y volver atrás resetea la pestaña a CHATS.
    var selectedTab by remember {
        mutableStateOf(
            when {
                !ScreenshotMode.enabled -> HomeTab.CHATS
                ScreenshotMode.screen == "peers" -> HomeTab.PEERS
                ScreenshotMode.screen == "settings" -> HomeTab.SETTINGS
                else -> HomeTab.CHATS
            },
        )
    }
    // Modal de bienvenida — `SettingKey.ONBOARDING_DISMISSED` recuerda
    // si el usuario marcó "no volver a mostrar".
    var showOnboarding by remember {
        mutableStateOf(!SettingStorage.getBoolean(SettingKey.ONBOARDING_DISMISSED, defaultValue = false))
    }

    val layout = LocalWindowLayout.current
    val railMode = layout.useNavigationRail
    val hinge = layout.hinge?.takeIf { it.isVertical && it.isSeparating }
    val twoPane = layout.widthClass == WindowWidthClass.Expanded || hinge != null

    val container = remember { AppContainer.current }
    // Notificaciones locales: cuando el usuario toca una notif de mensaje,
    // el manager emite el peerIdHex pedido; navegamos directo al chat.
    LaunchedEffect(Unit) {
        container.messageNotifications.navigateRequests.collect { peerHex ->
            val pid = runCatching { PeerID.fromHex(peerHex) }.getOrNull()
            if (pid != null) {
                profilePeerHex = null
                showStats = false
                showHelp = false
                helpSectionId = null
                selectedTab = HomeTab.CHATS
                activePeer = pid
            }
        }
    }
    // Cada cambio de chat abierto se informa al manager — usado para no
    // notificar mensajes del peer que el usuario ya está viendo y para
    // limpiar el conteo agregado al abrir su chat.
    LaunchedEffect(activePeer) {
        container.messageNotifications.setActiveChat(activePeer?.toHex())
    }
    LaunchedEffect(viewModel) {
        viewModel.openScanner.collect { showScanner = true }
    }

    val openPeer: (PeerID) -> Unit = { pid ->
        // Con dos paneles la conversación vive en la pestaña de Chats.
        if (twoPane) selectedTab = HomeTab.CHATS
        activePeer = pid
    }
    val selectTab: (HomeTab) -> Unit = { tab ->
        profilePeerHex = null
        showStats = false
        showHelp = false
        helpSectionId = null
        if (!twoPane) activePeer = null
        selectedTab = tab
    }

    if (showScanner) {
        PlatformBackHandler(enabled = true) { showScanner = false }
        QrScanScreen(
            onScanned = { raw ->
                showScanner = false
                viewModel.handleScannedQr(raw)
            },
            onClose = { showScanner = false },
        )
        return
    }

    CompositionLocalProvider(LocalRailMode provides railMode) {
        Row(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            if (railMode) {
                HomeRail(
                    selected = selectedTab,
                    onSelect = selectTab,
                    onScan = { viewModel.requestOpenScanner() },
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                HomeContent(
                    viewModel = viewModel,
                    activePeer = activePeer,
                    onActivePeerChange = { activePeer = it },
                    onOpenPeer = openPeer,
                    profilePeerHex = profilePeerHex,
                    onProfileChange = { profilePeerHex = it },
                    showStats = showStats,
                    onShowStatsChange = { showStats = it },
                    showHelp = showHelp,
                    onShowHelpChange = { showHelp = it },
                    helpSectionId = helpSectionId,
                    onHelpSectionChange = { helpSectionId = it },
                    selectedTab = selectedTab,
                    onSelectTab = selectTab,
                    railMode = railMode,
                    twoPane = twoPane,
                    hingeLeft = hinge?.let { it.left - if (railMode) RailTotalWidth else 0.dp },
                    hingeWidth = hinge?.let { it.right - it.left },
                )
            }
        }
    }

    // Modal de bienvenida — se monta encima de TODO. Sólo aparece la primera vez (o hasta
    // que el usuario lo desmarque).
    if (showOnboarding) {
        OnboardingModal(
            onDismiss = { dontShowAgain ->
                if (dontShowAgain) {
                    SettingStorage.saveBoolean(SettingKey.ONBOARDING_DISMISSED, true)
                }
                showOnboarding = false
            },
            onOpenHelp = { dontShowAgain ->
                if (dontShowAgain) {
                    SettingStorage.saveBoolean(SettingKey.ONBOARDING_DISMISSED, true)
                }
                showOnboarding = false
                showHelp = true
            },
        )
    }
}

@Composable
private fun HomeContent(
    viewModel: MeshStateViewModel,
    activePeer: PeerID?,
    onActivePeerChange: (PeerID?) -> Unit,
    onOpenPeer: (PeerID) -> Unit,
    profilePeerHex: String?,
    onProfileChange: (String?) -> Unit,
    showStats: Boolean,
    onShowStatsChange: (Boolean) -> Unit,
    showHelp: Boolean,
    onShowHelpChange: (Boolean) -> Unit,
    helpSectionId: String?,
    onHelpSectionChange: (String?) -> Unit,
    selectedTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit,
    railMode: Boolean,
    twoPane: Boolean,
    hingeLeft: Dp?,
    hingeWidth: Dp?,
) {
    // Pantalla de perfil — gana prioridad sobre chat para que el back vuelva al chat.
    profilePeerHex?.let { hex ->
        val profile = remember(hex, viewModel.peers.collectAsState().value) {
            viewModel.buildPeerProfile(hex)
        }
        if (profile != null) {
            PlatformBackHandler(enabled = true) { onProfileChange(null) }
            PeerProfileScreen(
                profile = profile,
                onBack = { onProfileChange(null) },
                onDeleteConversation = {
                    viewModel.deleteConversation(hex)
                    onProfileChange(null)
                    onActivePeerChange(null)
                },
            )
            return
        }
        onProfileChange(null)
    }

    if (showStats) {
        PlatformBackHandler(enabled = true) { onShowStatsChange(false) }
        val stats by viewModel.stats.collectAsState()
        StatsScreen(
            stats = stats,
            onBack = { onShowStatsChange(false) },
            onReset = { viewModel.resetStats() },
        )
        return
    }

    // Help: artículo individual gana sobre el índice (back vuelve al índice).
    helpSectionId?.let { id ->
        PlatformBackHandler(enabled = true) { onHelpSectionChange(null) }
        HelpArticleScreen(
            sectionId = id,
            onBack = { onHelpSectionChange(null) },
            onOpenSection = { newId -> onHelpSectionChange(newId) },
        )
        return
    }
    if (showHelp) {
        PlatformBackHandler(enabled = true) { onShowHelpChange(false) }
        HelpScreen(
            onBack = { onShowHelpChange(false) },
            onOpenSection = { onHelpSectionChange(it) },
        )
        return
    }

    if (activePeer != null && !twoPane) {
        PlatformBackHandler(enabled = true) { onActivePeerChange(null) }
        ConversationPane(
            viewModel = viewModel,
            peer = activePeer,
            onBack = { onActivePeerChange(null) },
            onOpenProfile = onProfileChange,
        )
        return
    }

    HomeTabsScaffold(
        viewModel = viewModel,
        selectedTab = selectedTab,
        onSelectTab = onSelectTab,
        onOpenPeer = onOpenPeer,
        onOpenStats = { onShowStatsChange(true) },
        onOpenHelp = { onShowHelpChange(true) },
        railMode = railMode,
        twoPane = twoPane,
        activePeer = activePeer,
        onClosePeer = { onActivePeerChange(null) },
        onOpenProfile = onProfileChange,
        hingeLeft = hingeLeft,
        hingeWidth = hingeWidth,
    )
}

/** Una conversación 1:1. Con [onBack] null va al lado de la lista y no lleva flecha. */
@Composable
private fun ConversationPane(
    viewModel: MeshStateViewModel,
    peer: PeerID,
    onBack: (() -> Unit)?,
    onOpenProfile: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = remember { AppContainer.current }
    val chatVm = remember(peer) { ChatConversationViewModel(container, peer) }
    val messages by chatVm.messages.collectAsState()
    val isConnected by chatVm.isConnected.collectAsState()
    val isVerified by chatVm.isVerified.collectAsState()
    val lastSeenMs by chatVm.lastSeenMs.collectAsState()
    val recordingDur by chatVm.recordingDurationMs.collectAsState()
    val showAdvancedInfo by viewModel.showAdvancedInfo.collectAsState()
    val transportSnapshot by chatVm.transportSnapshot.collectAsState()
    // key: al cambiar de conversación en el panel, el composer arranca con el borrador de la nueva.
    key(peer) {
        ChatScreen(
            peerDisplayName = chatVm.peerDisplayName,
            peerAvatarSeed = chatVm.peerAvatarSeed,
            isPeerConnected = isConnected,
            isPeerVerified = isVerified,
            peerLastSeenMs = lastSeenMs,
            messages = messages,
            onBack = onBack,
            onSend = { chatVm.sendText(it) },
            initialDraft = chatVm.draft,
            onDraftChanged = { chatVm.draft = it },
            onAttachImage = { bytes, name -> chatVm.sendImage(bytes, name) },
            recordingDurationMs = recordingDur,
            onStartVoiceRecording = { chatVm.startVoiceRecording() },
            onStopVoiceRecordingAndSend = { chatVm.stopVoiceRecordingAndSend() },
            onCancelVoiceRecording = { chatVm.cancelVoiceRecording() },
            onResendMessage = { id -> chatVm.resend(id) },
            onDeleteMessage = { id -> chatVm.deleteMessage(id) },
            onOpenProfile = { onOpenProfile(chatVm.peerAvatarSeed) },
            snackbarMessages = chatVm.snackbarEvents,
            showAdvancedInfo = showAdvancedInfo,
            transportSnapshot = transportSnapshot,
            modifier = modifier,
        )
    }
}

@Composable
private fun HomeTabsScaffold(
    viewModel: MeshStateViewModel,
    selectedTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit,
    onOpenPeer: (PeerID) -> Unit,
    onOpenStats: () -> Unit,
    onOpenHelp: () -> Unit,
    railMode: Boolean,
    twoPane: Boolean,
    activePeer: PeerID?,
    onClosePeer: () -> Unit,
    onOpenProfile: (String) -> Unit,
    hingeLeft: Dp?,
    hingeWidth: Dp?,
) {
    val nickname by viewModel.nickname.collectAsState()
    val meshActive by viewModel.meshActive.collectAsState()
    val peersMap by viewModel.peers.collectAsState()
    val hasInternet by viewModel.hasInternet.collectAsState()

    // Back-stack lógico de los tabs raíz:
    //   Stats → Settings (lo gestiona HomeContent; al volver selectedTab sigue en SETTINGS)
    //   Settings / Cercanos → Chats
    //   Chat abierto al lado de la lista → cerrarlo
    //   Chats → cerrar app (BackHandler disabled cuando estamos aquí)
    PlatformBackHandler(enabled = selectedTab != HomeTab.CHATS) {
        onSelectTab(HomeTab.CHATS)
    }
    PlatformBackHandler(enabled = selectedTab == HomeTab.CHATS && twoPane && activePeer != null) {
        onClosePeer()
    }
    val snackbarHostState = remember { SnackbarHostState() }
    var showShareSheet by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    val peers = remember(peersMap) {
        peersMap.values.map { kp ->
            PeerUiModel(
                peerId = kp.peerId.toHex(),
                nickname = kp.nickname ?: kp.peerId.toHex().take(8),
                isConnectedDirectly = kp.isDirectlyConnected,
                hopDistance = if (kp.isDirectlyConnected) 0 else null,
                signalStrength = if (kp.isDirectlyConnected) SignalStrength.STRONG else SignalStrength.WEAK,
            )
        }
    }

    val chats by viewModel.chats.collectAsState()
    val splitChats = twoPane && selectedTab == HomeTab.CHATS

    val topBar: @Composable () -> Unit = {
        NmTopBar(
            title = selectedTab.title,
            subtitle = when (selectedTab) {
                HomeTab.CHATS -> if (meshActive) "Mesh encendida" else if (hasInternet) "Por internet" else "Sin conexión"
                HomeTab.PEERS -> if (meshActive) "Buscando por Bluetooth" else "Mesh apagada"
                HomeTab.SETTINGS -> null
            },
            leading = if (railMode) null else ({ HomeLogo() }),
            actions = {
                if (selectedTab == HomeTab.CHATS) {
                    NmIconButton(
                        icon = NmIcons.Help,
                        contentDescription = "Ayuda",
                        onClick = onOpenHelp,
                        filled = true,
                    )
                }
            },
        )
    }

    Scaffold(
        topBar = { if (!splitChats) topBar() },
        bottomBar = {
            if (!railMode) {
                HomeBottomBar(
                    selected = selectedTab,
                    onSelect = onSelectTab,
                    onScan = { viewModel.requestOpenScanner() },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        // Arriba la barra de estado la deja NmTopBar (también cuando va dentro del panel de
        // la lista); abajo, la barra inferior o, con riel, la barra de navegación del sistema.
        contentWindowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
        ) {
            // Banner crítico: sin internet Y sin mesh → no se puede enviar
            // a NADIE (ni cercano ni lejano). Sugerimos encender mesh.
            val banner: @Composable () -> Unit = {
                if (!hasInternet && !meshActive && selectedTab != HomeTab.PEERS) {
                    OfflineBanner(onTurnOnMesh = { onSelectTab(HomeTab.PEERS) })
                }
            }
            when (selectedTab) {
                HomeTab.CHATS -> {
                    val list: @Composable (Modifier) -> Unit = { mod ->
                        ChatListScreen(
                            chats = chats,
                            modifier = mod,
                            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                            selectedId = if (splitChats) activePeer?.toHex() else null,
                            onChatClicked = { conversationId ->
                                runCatching { PeerID.fromHex(conversationId) }
                                    .getOrNull()?.let(onOpenPeer)
                            },
                        )
                    }
                    if (splitChats) {
                        Row(Modifier.fillMaxSize()) {
                            // Con bisagra la lista llena la mitad izquierda; si no, una columna fija.
                            val listWidth = hingeLeft?.coerceAtLeast(280.dp) ?: 380.dp
                            Column(Modifier.width(listWidth).fillMaxHeight()) {
                                topBar()
                                banner()
                                list(Modifier.weight(1f).fillMaxWidth())
                            }
                            if (hingeWidth != null && hingeWidth > 0.dp) {
                                Spacer(Modifier.width(hingeWidth).fillMaxHeight())
                            } else {
                                Box(
                                    Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(hairlineColor()),
                                )
                            }
                            Box(Modifier.weight(1f).fillMaxHeight()) {
                                if (activePeer != null) {
                                    ConversationPane(
                                        viewModel = viewModel,
                                        peer = activePeer,
                                        onBack = null,
                                        onOpenProfile = onOpenProfile,
                                    )
                                } else {
                                    EmptyState(
                                        title = "Elige una conversación",
                                        description = "Toca un chat de la lista, o busca a alguien en Cercanos " +
                                            "para escribirle por la mesh.",
                                        accentIcon = NmIcons.Chat,
                                        modifier = Modifier.statusBarsPadding(),
                                    )
                                }
                            }
                        }
                    } else {
                        banner()
                        list(Modifier.fillMaxSize().centeredContent())
                    }
                }
                HomeTab.PEERS -> {
                    val hasBluetooth by viewModel.hasBluetooth.collectAsState()
                    PeersScreen(
                        peers = peers,
                        isScanning = meshActive,
                        meshActive = meshActive,
                        hasBluetooth = hasBluetooth,
                        onToggleMesh = {
                            if (meshActive) viewModel.stopMesh() else viewModel.startMesh()
                        },
                        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                        onPeerClicked = { hex ->
                            runCatching { PeerID.fromHex(hex) }.getOrNull()?.let(onOpenPeer)
                        },
                        modifier = Modifier.fillMaxSize().centeredContent(),
                    )
                }
                HomeTab.SETTINGS -> {
                    banner()
                    val themeMode by viewModel.themeMode.collectAsState()
                    val relayEnabled by viewModel.relayEnabled.collectAsState()
                    val relayState by viewModel.relayState.collectAsState()
                    val showAdvancedInfo by viewModel.showAdvancedInfo.collectAsState()
                    SettingsScreen(
                        nickname = nickname,
                        fingerprint = viewModel.fingerprint,
                        peerIdHex = viewModel.peerIdHex,
                        themeMode = themeMode,
                        onThemeModeChange = viewModel::setThemeMode,
                        relayEnabled = relayEnabled,
                        relayState = relayState,
                        hasInternet = hasInternet,
                        onRelayEnabledChange = viewModel::setRelayEnabled,
                        showAdvancedInfo = showAdvancedInfo,
                        onShowAdvancedInfoChange = viewModel::setShowAdvancedInfo,
                        onNicknameChange = viewModel::setNickname,
                        onResetIdentity = viewModel::resetIdentity,
                        onShareQr = { showShareSheet = true },
                        onScanQr = { viewModel.requestOpenScanner() },
                        onOpenStats = onOpenStats,
                        onOpenHelp = onOpenHelp,
                        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                        modifier = Modifier.fillMaxSize().centeredContent(),
                    )
                }
            }
        }
    }

    if (showShareSheet) {
        val shareUrl = remember(nickname, viewModel.fingerprint, viewModel.peerIdHex) {
            viewModel.buildShareUrl()
        }
        val fingerprint = viewModel.fingerprint
        if (shareUrl != null && fingerprint != null) {
            QrShareSheet(
                shareUrl = shareUrl,
                displayName = nickname.ifBlank { viewModel.peerIdHex?.take(8) ?: "Tú" },
                fingerprintHex = fingerprint,
                onDismiss = { showShareSheet = false },
            )
        } else {
            showShareSheet = false
        }
    }
}

/** El logo de la app en la cabecera de Home (en el móvil; en tablet va en el riel). */
@Composable
private fun HomeLogo() {
    Image(
        painter = painterResource(Res.drawable.logo),
        contentDescription = "Neo Mambí",
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(11.dp)),
    )
}

/**
 * Banner que aparece arriba cuando el dispositivo no tiene internet
 * Y la mesh BLE está apagada. En ese estado la app no puede mandar
 * mensajes a nadie — ni cerca ni lejos. Le proponemos al usuario
 * encender la mesh con un tap, que es lo que está a su alcance.
 */
@Composable
private fun OfflineBanner(onTurnOnMesh: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onTurnOnMesh)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = NmIcons.WifiOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sin internet",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    text = "Toca para encender la mesh y chatear con cercanos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Icon(
                imageVector = NmIcons.Bluetooth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
