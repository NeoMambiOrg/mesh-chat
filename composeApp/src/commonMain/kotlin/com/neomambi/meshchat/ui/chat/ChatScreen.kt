// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.chat

import com.neomambi.meshchat.ui.icons.Clock
import com.neomambi.meshchat.ui.icons.Close
import com.neomambi.meshchat.ui.icons.File
import com.neomambi.meshchat.ui.icons.Help
import com.neomambi.meshchat.ui.icons.Lock
import com.neomambi.meshchat.ui.icons.Mic
import com.neomambi.meshchat.ui.icons.Pause
import com.neomambi.meshchat.ui.icons.Play
import com.neomambi.meshchat.ui.icons.Refresh
import com.neomambi.meshchat.ui.icons.Send
import com.neomambi.meshchat.ui.icons.Verified
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.neomambi.meshchat.ui.design.BumpRise
import com.neomambi.meshchat.ui.design.ChatColumnWidth
import com.neomambi.meshchat.ui.design.DockEdge
import com.neomambi.meshchat.ui.design.NmIconButton
import com.neomambi.meshchat.ui.design.centeredContent
import com.neomambi.meshchat.ui.design.dockedBar
import com.neomambi.meshchat.ui.design.hairlineColor
import com.neomambi.meshchat.ui.icons.Back
import com.neomambi.meshchat.ui.icons.Info
import com.neomambi.meshchat.ui.icons.NmIcons
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.neomambi.meshchat.AppContainer
import com.neomambi.meshchat.platform.AudioPlayerState
import com.neomambi.meshchat.ui.components.PeerAvatar
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.name
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.toLocalDateTime

/** Datos UI-ready para un mensaje individual en la conversación. */
data class ChatMessageUiModel(
    val id: String,
    val senderName: String,
    val senderSeed: String,
    val isOutgoing: Boolean,
    val content: String,
    val timestampLabel: String,
    val isEncrypted: Boolean,
    val attachment: ChatAttachmentUiModel? = null,
    val deliveryStatus: com.neomambi.meshchat.data.DeliveryStatus =
        com.neomambi.meshchat.data.DeliveryStatus.SENT,
    /** Epoch UTC ms del envío original — para el modal de info avanzada. */
    val timestampMs: Long = 0L,
    /** Epoch UTC ms del último intento (envío o reenvío). */
    val lastAttemptMs: Long = 0L,
)

/**
 * Estado live del transporte para esta conversación, usado por el modal de
 * "Información avanzada" del mensaje. No vive dentro de [ChatMessageUiModel]
 * porque es información volátil, válida en el momento de abrir el modal.
 */
data class ChatTransportSnapshot(
    val isPeerDirectlyConnected: Boolean,
    val bleLinkCount: Int,
    val relayConnected: Boolean,
    val peerIdHex: String,
    /**
     * Estado de la sesión Noise con el peer: "established" / "handshaking"
     * / "none" / "failed:<reason>" / "unknown". Cuando un mensaje queda en
     * QUEUED, ver "none" o "handshaking" aquí explica por qué no salió.
     */
    val noiseSessionState: String = "unknown",
    /** True si el peer está en PeerManager (visto recientemente). */
    val peerInCatalog: Boolean = false,
    /**
     * Lista de link IDs BLE activos AHORA. Cuando la app emite un packet
     * por `broadcast`, se escribe en TODOS estos links a la vez. El usuario
     * lo usa para verificar que hay redundancia (BLE directo + nodo): si
     * sólo aparece un link, no hay camino alterno si éste cae.
     */
    val bleLinkIds: List<String> = emptyList(),
)

data class ChatAttachmentUiModel(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val localPath: String,
) {
    val isImage: Boolean get() = mimeType.startsWith("image/")
    val isAudio: Boolean get() = mimeType.startsWith("audio/")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    peerDisplayName: String,
    peerAvatarSeed: String,
    isPeerConnected: Boolean,
    isPeerVerified: Boolean = false,
    /**
     * Epoch ms del último announce visto del peer. Sólo se usa cuando
     * `isPeerConnected == false` — la UI muestra "Visto hace Xs" mientras
     * el peer siga en el catálogo de PeerManager pero sin link directo.
     */
    peerLastSeenMs: Long? = null,
    messages: List<ChatMessageUiModel>,
    /** null cuando el chat va al lado de la lista (tablet, plegable abierto): sin flecha. */
    onBack: (() -> Unit)?,
    onSend: (String) -> Unit,
    onAttachImage: (bytes: ByteArray, fileName: String) -> Unit,
    /** ms en curso si grabamos voice note; null si no. */
    recordingDurationMs: Long?,
    onStartVoiceRecording: () -> Unit,
    onStopVoiceRecordingAndSend: () -> Unit,
    onCancelVoiceRecording: () -> Unit,
    onResendMessage: (String) -> Unit = {},
    onDeleteMessage: (String) -> Unit = {},
    onOpenProfile: () -> Unit = {},
    snackbarMessages: SharedFlow<String>? = null,
    showAdvancedInfo: Boolean = false,
    transportSnapshot: ChatTransportSnapshot? = null,
    /** Texto con el que arranca el composer (borrador guardado). */
    initialDraft: String = "",
    /** Se llama con cada cambio del composer, para guardar el borrador. */
    onDraftChanged: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf(initialDraft) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    var messageToDelete by remember { mutableStateOf<String?>(null) }
    var showVerificationHelp by remember { mutableStateOf(false) }
    var messageForInfo by remember { mutableStateOf<ChatMessageUiModel?>(null) }
    // Tick para refrescar el "Visto hace Xs" del header cuando el peer está
    // desconectado pero todavía en el catálogo. Sin el ticker, el label se
    // queda congelado entre cambios de estado del flow de peers.
    var nowTick by remember { mutableStateOf(com.neomambi.freedom.mesh.platform.Clock.nowMillis()) }
    LaunchedEffect(peerLastSeenMs, isPeerConnected) {
        // Solo arrancamos el ticker si estamos en el estado donde tiene sentido
        // mostrar "Visto hace Xs". El effect se cancela al cambiar la key
        // (peer reconectó o el lastSeen cambió).
        if (!isPeerConnected && peerLastSeenMs != null) {
            while (true) {
                kotlinx.coroutines.delay(5_000)
                nowTick = com.neomambi.freedom.mesh.platform.Clock.nowMillis()
            }
        }
    }
    // Tap-anywhere-on-the-message-area dismisses the soft keyboard. iOS lo
    // espera por convención (no hay swipe-down universal); Android lo agradece.
    val dismissKeyboardModifier = Modifier.pointerInput(Unit) {
        detectTapGestures(onTap = { focusManager.clearFocus() })
    }

    if (snackbarMessages != null) {
        LaunchedEffect(snackbarMessages) {
            snackbarMessages.collect { msg -> snackbarHostState.showSnackbar(msg) }
        }
    }

    // FileKit picker para imágenes — devuelve PlatformFile? con los bytes.
    val imagePicker = rememberFilePickerLauncher(type = FileKitType.Image) { file: PlatformFile? ->
        if (file == null) return@rememberFilePickerLauncher
        scope.launch {
            val bytes = runCatching { file.readBytes() }.getOrNull() ?: return@launch
            val name = file.name.ifBlank { "imagen.jpg" }
            onAttachImage(bytes, name)
        }
    }

    // Auto-scroll al fondo cuando llega un mensaje nuevo
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            // Cabecera al estilo de Neo Mambí: flecha en pastilla, avatar y nombre a la
            // izquierda y raya fina debajo. Sin [onBack] (chat abierto al lado de la lista en
            // tablet o plegable) no hay flecha.
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(start = if (onBack != null) 8.dp else 16.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (onBack != null) {
                        NmIconButton(
                            icon = NmIcons.Back,
                            contentDescription = "Volver",
                            onClick = onBack,
                            filled = true,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        // Tap en cualquier parte de la cabecera (avatar + nombre)
                        // abre el perfil. Convención de WhatsApp y similares.
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenProfile)
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                    ) {
                        PeerAvatar(
                            seed = peerAvatarSeed,
                            label = peerDisplayName,
                            size = 40.dp,
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = peerDisplayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            PeerStatusIndicator(
                                isConnected = isPeerConnected,
                                isVerified = isPeerVerified,
                                lastSeenMs = peerLastSeenMs,
                                nowMs = nowTick,
                                onHelpClick = { showVerificationHelp = true },
                            )
                        }
                    }
                    NmIconButton(
                        icon = NmIcons.Info,
                        contentDescription = "Perfil",
                        onClick = onOpenProfile,
                        filled = true,
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(hairlineColor()),
                )
            }
        },
        bottomBar = {
            // navigationBarsPadding primero consume el inset de la barra de
            // 3 botones; imePadding después añade SÓLO la parte del teclado
            // que excede ese inset. Total = max(nav, ime): input siempre
            // visible, tanto con teclado abajo como arriba.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .dockedBar(DockEdge.Bottom, MaterialTheme.colorScheme.surface, hairlineColor(), elevation = 12.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(top = BumpRise)
            ) {
                Box(Modifier.centeredContent(ChatColumnWidth)) {
                if (recordingDurationMs != null) {
                    RecordingOverlay(
                        durationMs = recordingDurationMs,
                        onCancel = onCancelVoiceRecording,
                    )
                } else {
                    ChatInputRow(
                        draft = draft,
                        onDraftChange = { draft = it; onDraftChanged(it) },
                        onSend = {
                            if (draft.isNotBlank()) { onSend(draft.trim()); draft = ""; onDraftChanged("") }
                        },
                        onAttachImage = { imagePicker.launch() },
                        onStartVoiceRecording = onStartVoiceRecording,
                        onStopVoiceRecordingAndSend = onStopVoiceRecordingAndSend,
                    )
                }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { inner ->
        // En pantallas anchas los mensajes no se estiran de borde a borde: se quedan en una
        // columna de lectura cómoda centrada, como en Neo Mambí.
        BoxWithConstraints(Modifier.fillMaxSize()) {
        val sideGutter = ((maxWidth - ChatColumnWidth) / 2).coerceAtLeast(0.dp) + 12.dp
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .then(dismissKeyboardModifier),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Aún no hay mensajes con $peerDisplayName.\nDi hola con un mensaje cifrado de extremo a extremo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .then(dismissKeyboardModifier),
                state = listState,
                contentPadding = PaddingValues(horizontal = sideGutter, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(
                        msg = msg,
                        showInfoButton = showAdvancedInfo,
                        onResend = { onResendMessage(msg.id) },
                        onLongPress = { messageToDelete = msg.id },
                        onShowInfo = { messageForInfo = msg },
                    )
                }
            }
        }
        }
    }

    if (showVerificationHelp) {
        VerificationHelpDialog(onDismiss = { showVerificationHelp = false })
    }

    messageForInfo?.let { msg ->
        MessageInfoDialog(
            msg = msg,
            snapshot = transportSnapshot,
            onDismiss = { messageForInfo = null },
        )
    }

    val msgIdToDelete = messageToDelete
    if (msgIdToDelete != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { messageToDelete = null },
            title = { Text("¿Eliminar mensaje?") },
            text = {
                Text(
                    "Se borrará sólo de este dispositivo. La otra persona " +
                        "conservará su copia.",
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    onDeleteMessage(msgIdToDelete)
                    messageToDelete = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { messageToDelete = null }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun ChatBubble(
    msg: ChatMessageUiModel,
    showInfoButton: Boolean = false,
    onResend: () -> Unit = {},
    onLongPress: () -> Unit = {},
    onShowInfo: () -> Unit = {},
) {
    val isOut = msg.isOutgoing
    val container = if (isOut)
        MaterialTheme.colorScheme.primaryContainer
    else
        MaterialTheme.colorScheme.surfaceVariant
    val onContainer = if (isOut)
        MaterialTheme.colorScheme.onPrimaryContainer
    else
        MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isOut) Alignment.End else Alignment.Start,
    ) {
    Row(
        horizontalArrangement = if (isOut) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Botón de reenvío a la izquierda de la burbuja outgoing si está FAILED.
        if (isOut && msg.deliveryStatus == com.neomambi.meshchat.data.DeliveryStatus.FAILED) {
            IconButton(
                onClick = onResend,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = NmIcons.Refresh,
                    contentDescription = "Reenviar",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isOut) 18.dp else 4.dp,
                bottomEnd = if (isOut) 4.dp else 18.dp,
            ),
            color = container,
            modifier = Modifier
                .widthIn(max = 280.dp)
                // Long-press en cualquier punto de la burbuja → callback al
                // composable padre, que abre el diálogo de "Eliminar mensaje".
                .pointerInput(msg.id) {
                    detectTapGestures(onLongPress = { onLongPress() })
                },
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!isOut) {
                    Text(
                        text = msg.senderName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                }
                msg.attachment?.let { AttachmentTile(it, onContainer) }
                if (msg.content.isNotEmpty()) {
                    Text(
                        text = msg.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = onContainer,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = msg.timestampLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = onContainer.copy(alpha = 0.7f),
                    )
                    if (msg.isEncrypted) {
                        Icon(
                            imageVector = NmIcons.Lock,
                            contentDescription = null,
                            tint = onContainer.copy(alpha = 0.7f),
                            modifier = Modifier.size(12.dp),
                        )
                    }
                    if (isOut) {
                        DeliveryTick(msg.deliveryStatus, onContainer)
                    }
                }
            }
        }
    }
        if (showInfoButton) {
            androidx.compose.material3.TextButton(
                onClick = onShowInfo,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.padding(top = 2.dp),
            ) {
                Icon(
                    imageVector = NmIcons.Info,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    text = "Info",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DeliveryTick(
    status: com.neomambi.meshchat.data.DeliveryStatus,
    onContainer: androidx.compose.ui.graphics.Color,
) {
    // QUEUED → reloj vectorial (era ⏳). El resto siguen siendo ticks WhatsApp-style
    // (✓ / ✓✓ / ✗) — convención casi universal; Material no tiene un equivalente
    // visualmente tan compacto, así que los conservamos como texto.
    if (status == com.neomambi.meshchat.data.DeliveryStatus.QUEUED) {
        Icon(
            imageVector = NmIcons.Clock,
            contentDescription = "Pendiente",
            tint = onContainer.copy(alpha = 0.7f),
            modifier = Modifier.size(12.dp),
        )
        return
    }
    val (text, color) = when (status) {
        com.neomambi.meshchat.data.DeliveryStatus.QUEUED -> "" to onContainer
        com.neomambi.meshchat.data.DeliveryStatus.SENT -> "✓" to onContainer.copy(alpha = 0.7f)
        com.neomambi.meshchat.data.DeliveryStatus.DELIVERED -> "✓✓" to onContainer.copy(alpha = 0.7f)
        com.neomambi.meshchat.data.DeliveryStatus.READ -> "✓✓" to androidx.compose.ui.graphics.Color(0xFF1E88E5)
        com.neomambi.meshchat.data.DeliveryStatus.FAILED -> "✗" to MaterialTheme.colorScheme.error
    }
    Text(text = text, style = MaterialTheme.typography.labelSmall, color = color)
}

@Composable
private fun AttachmentTile(att: ChatAttachmentUiModel, contentColor: androidx.compose.ui.graphics.Color) {
    when {
        att.isImage -> ImageAttachmentTile(att)
        att.isAudio -> AudioAttachmentTile(att)
        else -> GenericAttachmentTile(att)
    }
}

@Composable
private fun ImageAttachmentTile(att: ChatAttachmentUiModel) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
    ) {
        Column {
            AsyncImage(
                model = "file://${att.localPath}",
                contentDescription = att.fileName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = att.fileName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatSize(att.sizeBytes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AudioAttachmentTile(att: ChatAttachmentUiModel) {
    val container = remember { AppContainer.current }
    val player = remember { container.audioPlayer }
    val state by player.state.collectAsState()
    val scope = rememberCoroutineScope()

    val isThisPlaying = state is AudioPlayerState.Playing
    val isThisPaused = state is AudioPlayerState.Paused
    // Heurística simple: el player es singleton; si está playing/paused, asumimos
    // que es esta tile (no soportamos múltiples reproducciones simultáneas).

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable {
                        scope.launch {
                            when {
                                isThisPlaying -> player.pause()
                                isThisPaused -> player.resume()
                                else -> player.play(att.localPath)
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isThisPlaying) NmIcons.Pause else NmIcons.Play,
                    contentDescription = if (isThisPlaying) "Pausar" else "Reproducir",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Nota de voz",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = formatAudioDuration(state) ?: formatSize(att.sizeBytes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GenericAttachmentTile(att: ChatAttachmentUiModel) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = NmIcons.File,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(att.fileName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(formatSize(att.sizeBytes), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun formatAudioDuration(state: AudioPlayerState): String? {
    val (pos, dur) = when (state) {
        is AudioPlayerState.Playing -> state.positionMs to state.durationMs
        is AudioPlayerState.Paused -> state.positionMs to state.durationMs
        else -> return null
    }
    val posSec = (pos / 1000L).toInt()
    val durSec = (dur / 1000L).toInt()
    return "${posSec / 60}:${(posSec % 60).toString().padStart(2, '0')} / ${durSec / 60}:${(durSec % 60).toString().padStart(2, '0')}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatInputRow(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onAttachImage: () -> Unit,
    onStartVoiceRecording: () -> Unit,
    onStopVoiceRecordingAndSend: () -> Unit,
) {
    // Pill flotante: sin Surface exterior (esa pintaba un rectángulo edge-to-
    // edge con el color `surface`, lo que se veía como "borde cuadrado"
    // alrededor del oval). Ahora solo está el pill ovalado con borde sutil
    // (`outlineVariant` al 60%) y un pelín de tonalElevation para separarlo
    // visualmente del background. BasicTextField sin decoración propia —
    // placeholder y cursor los pintamos a mano.
    androidx.compose.material3.Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        // Sobre la barra acoplada: la pastilla tenue con raya fina de Neo Mambí.
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(width = 1.dp, color = hairlineColor()),
    ) {
        Row(
            modifier = Modifier.padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (draft.isEmpty()) {
                    Text(
                        text = "Mensaje",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                androidx.compose.foundation.text.BasicTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(
                        MaterialTheme.colorScheme.primary,
                    ),
                    maxLines = 5,
                )
            }
            SendButton(enabled = draft.isNotBlank(), onClick = onSend)
        }
    }
}

/**
 * Botón 🎙 con detección de press-and-hold:
 *  - Down → [onStart]
 *  - Up (normal release o cancel) → [onEnd] (que envía o descarta según duración)
 *
 * Si el usuario arrastra fuera del botón el evento de release sigue siendo "up"
 * y se trata como envío. Para cancelación explícita el usuario tiene el botón
 * ✕ en el [RecordingOverlay].
 */
@Composable
private fun HoldToRecordButton(onStart: () -> Unit, onEnd: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        onStart()
                        // Espera Up o cancelación; ambas terminan la grabación.
                        waitForUpOrCancellation()
                        onEnd()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = NmIcons.Mic,
            contentDescription = "Grabar nota de voz",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Overlay que reemplaza el input mientras se está grabando. */
@Composable
private fun RecordingOverlay(durationMs: Long, onCancel: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Punto rojo pulsante (animación implícita con `infiniteTransition`)
            val infinite = androidx.compose.animation.core.rememberInfiniteTransition(label = "rec")
            val alpha by infinite.animateFloat(
                initialValue = 0.4f,
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(durationMillis = 600),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
                ),
                label = "rec-alpha",
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = alpha)),
            )
            Text(
                text = formatDuration(durationMs),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Grabando…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            // Botón cancelar
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .clickable(onClick = onCancel),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = NmIcons.Close,
                    contentDescription = "Cancelar grabación",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).toInt()
    val m = totalSec / 60
    val s = totalSec % 60
    return "$m:${s.toString().padStart(2, '0')}"
}

@Composable
private fun CircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun SendButton(enabled: Boolean, onClick: () -> Unit) {
    val bg = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = NmIcons.Send,
            contentDescription = "Enviar",
            tint = fg,
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${(bytes / 1024)} KB"
    else -> "${(bytes / (1024 * 1024))} MB"
}

/**
 * Indicador unificado de "conectado + verificado" en la cabecera del chat.
 * Sustituye al texto plano "en línea / no visible" + palomita aparte en el
 * avatar. Reglas:
 *  - Desconectado → punto gris + "no visible".
 *  - Conectado y verificado → punto verde con palomita + "verificado".
 *  - Conectado pero no verificado → punto verde + "no verificado" en rojo +
 *    botón de ayuda que explica cómo verificar.
 */
@Composable
private fun PeerStatusIndicator(
    isConnected: Boolean,
    isVerified: Boolean,
    lastSeenMs: Long?,
    nowMs: Long,
    onHelpClick: () -> Unit,
) {
    val verifiedColor = androidx.compose.ui.graphics.Color(0xFF1FBA66) // verde "verified" estable
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(
                    when {
                        !isConnected -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        isVerified -> verifiedColor
                        else -> MaterialTheme.colorScheme.primary
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isConnected && isVerified) {
                Icon(
                    imageVector = NmIcons.Verified,
                    contentDescription = null,
                    tint = verifiedColor,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
        when {
            !isConnected -> Text(
                text = disconnectedLabel(lastSeenMs, nowMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            isVerified -> Text(
                text = "verificado",
                style = MaterialTheme.typography.labelSmall,
                color = verifiedColor,
            )
            else -> {
                Text(
                    text = "no verificado",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
                // El click del icono se consume aquí mismo y NO sube al Row
                // padre (que abre el perfil). Compose hace ese stopPropagation
                // automáticamente al detectar un `clickable` interno.
                IconButton(
                    onClick = onHelpClick,
                    modifier = Modifier.size(20.dp),
                ) {
                    Icon(
                        imageVector = NmIcons.Help,
                        contentDescription = "Cómo verificar a este contacto",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VerificationHelpDialog(onDismiss: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Qué significa \"verificado\"?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Verificar a un contacto cara a cara confirma que las " +
                        "claves que esta app está usando son realmente las suyas, y " +
                        "no las de alguien que se hace pasar por esa persona.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Cómo verificar:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "1) Cuando estén juntos en persona, abre Ajustes y " +
                        "toca \"Escanear\".\n" +
                        "2) Pide a tu contacto que abra Ajustes → \"Mi QR\".\n" +
                        "3) Escanea su código. Si el código de seguridad coincide, " +
                        "queda marcado como verificado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Mientras no esté verificado, los mensajes siguen " +
                        "cifrados, pero no hay garantía de que estás hablando con " +
                        "la persona correcta.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Entendido")
            }
        },
    )
}

/**
 * Modal con metadatos de debug de un mensaje. Sólo se muestra cuando la
 * preferencia "Información avanzada" (Ajustes) está activa. Pensado para
 * diagnosticar entregas que se atascan o paquetes que no llegan.
 */
@Composable
private fun MessageInfoDialog(
    msg: ChatMessageUiModel,
    snapshot: ChatTransportSnapshot?,
    onDismiss: () -> Unit,
) {
    val statusLabel = when (msg.deliveryStatus) {
        com.neomambi.meshchat.data.DeliveryStatus.QUEUED -> "En cola (sin conexión)"
        com.neomambi.meshchat.data.DeliveryStatus.SENT -> "Enviado, sin confirmación"
        com.neomambi.meshchat.data.DeliveryStatus.DELIVERED -> "Entregado al destinatario"
        com.neomambi.meshchat.data.DeliveryStatus.READ -> "Leído por el destinatario"
        com.neomambi.meshchat.data.DeliveryStatus.FAILED -> "Falló (timeout 30s sin ack)"
    }
    val transportNow = when {
        snapshot == null -> "—"
        snapshot.isPeerDirectlyConnected -> "Peer conectado directo (BLE)"
        snapshot.bleLinkCount > 0 && snapshot.relayConnected -> "BLE (${snapshot.bleLinkCount} enlaces) + Relay"
        snapshot.bleLinkCount > 0 -> "BLE (${snapshot.bleLinkCount} enlaces)"
        snapshot.relayConnected -> "Relay por internet"
        else -> "Sin transporte (mensajes nuevos quedarían en cola)"
    }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Información del mensaje") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoRow("Dirección", if (msg.isOutgoing) "Saliente" else "Entrante")
                InfoRow("Estado", statusLabel)
                InfoRow("Cifrado E2E", if (msg.isEncrypted) "Sí (Noise)" else "No")
                InfoRow("ID del mensaje", msg.id)
                if (!msg.isOutgoing) {
                    InfoRow("Peer origen", msg.senderSeed.take(16) + "…")
                }
                InfoRow("Enviado", formatAbsoluteTime(msg.timestampMs))
                if (msg.lastAttemptMs > 0 && msg.lastAttemptMs != msg.timestampMs) {
                    InfoRow("Último intento", formatAbsoluteTime(msg.lastAttemptMs))
                }
                msg.attachment?.let {
                    InfoRow("Adjunto", "${it.fileName} · ${formatSize(it.sizeBytes)}")
                }
                if (snapshot != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Transporte ahora",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    InfoRow("Conectividad", transportNow)
                    InfoRow("Peer", snapshot.peerIdHex.take(16) + "…")
                    InfoRow(
                        "Peer en catálogo",
                        if (snapshot.peerInCatalog) "sí (visto recientemente)" else "no",
                    )
                    InfoRow("Sesión Noise", snapshot.noiseSessionState)
                    InfoRow(
                        "Links activos",
                        if (snapshot.bleLinkIds.isEmpty()) "ninguno"
                        else snapshot.bleLinkIds.joinToString(", ") { it.take(20) + "…" },
                    )
                    if (snapshot.bleLinkIds.size == 1 && snapshot.isPeerDirectlyConnected) {
                        Text(
                            text = "⚠ Sólo hay un camino BLE. Si este link cae, no " +
                                "hay redundancia (el nodo no aparece en la lista, no " +
                                "podrá actuar como respaldo).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Esta vista no rastrea por qué nodos viajó cada paquete " +
                        "individualmente — la mesh hace flood con dedupe por ID, " +
                        "así que un mismo paquete puede llegar por varios caminos.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        },
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 100.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Etiqueta del peer cuando NO está directamente conectado. Si todavía está
 * en el catálogo (no llegó LEAVE y no expiró por inactividad) mostramos
 * "Visto hace Xs/min" para señalizar que la app sabe que estaba ahí hace
 * poco. Si no, caemos a "no visible".
 */
private fun disconnectedLabel(lastSeenMs: Long?, nowMs: Long): String {
    if (lastSeenMs == null) return "no visible"
    val elapsedSec = ((nowMs - lastSeenMs).coerceAtLeast(0L) / 1000L).toInt()
    return when {
        elapsedSec < 5 -> "Visto hace instantes"
        elapsedSec < 60 -> "Visto hace ${elapsedSec}s"
        elapsedSec < 3600 -> "Visto hace ${elapsedSec / 60}min"
        else -> "no visible"
    }
}

private fun formatAbsoluteTime(ms: Long): String {
    if (ms <= 0L) return "—"
    val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(ms)
    val local = instant.toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
    val hh = local.hour.toString().padStart(2, '0')
    val mm = local.minute.toString().padStart(2, '0')
    val ss = local.second.toString().padStart(2, '0')
    val day = local.date
    return "$day $hh:$mm:$ss"
}
