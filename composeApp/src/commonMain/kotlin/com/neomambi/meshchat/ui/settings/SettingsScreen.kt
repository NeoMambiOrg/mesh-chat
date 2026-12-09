// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.settings

import com.neomambi.meshchat.ui.icons.Code
import com.neomambi.meshchat.ui.icons.IconTone
import com.neomambi.meshchat.ui.icons.IconTile
import com.neomambi.meshchat.ui.icons.QrCode
import com.neomambi.meshchat.ui.icons.Palette
import com.neomambi.meshchat.ui.icons.CloudOff
import com.neomambi.meshchat.ui.icons.Bug
import com.neomambi.meshchat.ui.icons.ChevronRight
import com.neomambi.meshchat.ui.icons.Cloud
import com.neomambi.meshchat.ui.icons.Edit
import com.neomambi.meshchat.ui.icons.ExternalLink
import com.neomambi.meshchat.ui.icons.File
import com.neomambi.meshchat.ui.icons.Help
import com.neomambi.meshchat.ui.icons.Moon
import com.neomambi.meshchat.ui.icons.Scan
import com.neomambi.meshchat.ui.icons.Shield
import com.neomambi.meshchat.ui.icons.Sun
import com.neomambi.meshchat.ui.icons.NmIcons
import com.neomambi.meshchat.ui.PlatformBackHandler
import com.neomambi.meshchat.ui.licenses.OpenSourceLicensesScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neomambi.freedom.mesh.relay.RelayState
import com.neomambi.meshchat.theme.ThemeMode
import com.neomambi.meshchat.ui.components.PeerAvatar

@Composable
fun SettingsScreen(
    nickname: String,
    fingerprint: String?,
    peerIdHex: String?,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    relayEnabled: Boolean,
    relayState: RelayState,
    hasInternet: Boolean,
    onRelayEnabledChange: (Boolean) -> Unit,
    showAdvancedInfo: Boolean,
    onShowAdvancedInfoChange: (Boolean) -> Unit,
    onNicknameChange: (String) -> Unit,
    onResetIdentity: () -> Unit,
    onShareQr: () -> Unit,
    onScanQr: () -> Unit,
    onOpenStats: () -> Unit = {},
    onOpenHelp: () -> Unit = {},
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var showNicknameDialog by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    // Licencias: pantalla local de Ajustes, sin red (los textos van en la app).
    if (showLicenses) {
        PlatformBackHandler(enabled = true) { showLicenses = false }
        OpenSourceLicensesScreen(onBack = { showLicenses = false })
        return
    }

    LazyColumn(modifier = modifier, contentPadding = contentPadding) {
        item {
            IdentityCard(
                nickname = nickname,
                seed = peerIdHex ?: nickname,
                onEdit = { showNicknameDialog = true },
            )
        }
        item { Spacer(Modifier.height(16.dp)) }

        item {
            SectionHeader("Tu código de seguridad")
        }
        item {
            FingerprintCard(fingerprint = fingerprint)
        }
        item { Spacer(Modifier.height(8.dp)) }
        item {
            QrActionsRow(
                onShareQr = onShareQr,
                onScanQr = onScanQr,
            )
        }

        item { Spacer(Modifier.height(16.dp)) }

        item { SectionHeader("Internet") }
        item {
            RelayToggleRow(
                enabled = relayEnabled,
                state = relayState,
                hasInternet = hasInternet,
                onToggle = { onRelayEnabledChange(!relayEnabled) },
            )
        }

        item { Spacer(Modifier.height(16.dp)) }

        item { SectionHeader("Apariencia") }
        item {
            ThemeModeSelector(
                current = themeMode,
                onChange = onThemeModeChange,
            )
        }

        item { Spacer(Modifier.height(16.dp)) }

        item { SectionHeader("Red mesh") }
        item {
            ActionRow(
                label = "Estadísticas",
                description = "Tu tráfico, peers vistos, sesión actual.",
                onClick = onOpenStats,
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
        item {
            AdvancedInfoToggleRow(
                enabled = showAdvancedInfo,
                onToggle = { onShowAdvancedInfoChange(!showAdvancedInfo) },
            )
        }

        item { Spacer(Modifier.height(16.dp)) }

        item { SectionHeader("Ayuda") }
        item {
            HelpEntryRow(onClick = onOpenHelp)
        }

        item { Spacer(Modifier.height(24.dp)) }

        item { SectionHeader("Privacidad") }
        item {
            DangerActionRow(
                label = "Reiniciar mi identidad",
                description = "Genera nuevas claves y borra tus conversaciones, adjuntos y contactos.",
                onClick = { showResetDialog = true },
            )
        }

        item { Spacer(Modifier.height(24.dp)) }

        item { SectionHeader("Legal") }
        item {
            LegalLinkRow(
                icon = NmIcons.Shield,
                label = "Política de privacidad",
                description = "Cómo tratamos tus datos en Neo Mambí Mesh Chat.",
                onClick = { uriHandler.openUri("https://web.neomambi.com/mesh-chat/privacy_es") },
            )
        }
        item {
            LegalLinkRow(
                icon = NmIcons.File,
                label = "Términos y condiciones",
                description = "Las reglas para usar Neo Mambí Mesh Chat.",
                onClick = { uriHandler.openUri("https://web.neomambi.com/mesh-chat/terms_es") },
            )
        }
        item {
            ActionRow(
                label = "Licencias de código abierto",
                description = "bitchat, bitchat-android y otras bibliotecas que usa la app.",
                onClick = { showLicenses = true },
            )
        }
        item { Spacer(Modifier.height(48.dp)) }
    }

    if (showNicknameDialog) {
        NicknameDialog(
            current = nickname,
            onDismiss = { showNicknameDialog = false },
            onSave = { newName ->
                onNicknameChange(newName)
                showNicknameDialog = false
            },
        )
    }

    if (showResetDialog) {
        ResetDialog(
            onConfirm = {
                showResetDialog = false
                onResetIdentity()
            },
            onDismiss = { showResetDialog = false },
        )
    }
}

@Composable
private fun IdentityCard(nickname: String, seed: String, onEdit: () -> Unit) {
    val hasName = nickname.isNotBlank()
    val displayName = if (hasName) nickname else "Sin nombre"
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PeerAvatar(seed = seed, label = displayName, size = 72.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (hasName) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                    )
                    Spacer(Modifier.size(8.dp))
                    Icon(
                        imageVector = NmIcons.Edit,
                        contentDescription = "Editar nombre",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = "Tu identidad local — vive solo en este dispositivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun NicknameDialog(
    current: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var draft by remember(current) { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tu nombre") },
        text = {
            Column {
                Text(
                    text = "Así te verán los demás en sus chats. Puedes cambiarlo cuando quieras.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(64) },
                    placeholder = { Text("Escribe un nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(draft.trim()) }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

@Composable
private fun FingerprintCard(fingerprint: String?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Comparte este código con quien quieras verificar tu identidad de forma segura.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = fingerprint?.chunked(8)?.joinToString(" ") ?: "Generando…",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RelayToggleRow(
    enabled: Boolean,
    state: RelayState,
    hasInternet: Boolean,
    onToggle: () -> Unit,
) {
    val (statusText, statusColor) = when {
        !enabled -> "Apagado" to MaterialTheme.colorScheme.onSurfaceVariant
        !hasInternet -> "Sin internet" to MaterialTheme.colorScheme.error
        state is RelayState.Connected -> {
            val pending = state.pendingCount
            val text = if (pending > 0) "Conectado · $pending pendientes" else "Conectado"
            text to MaterialTheme.colorScheme.primary
        }
        state is RelayState.Authenticating -> "Autenticando…" to MaterialTheme.colorScheme.onSurfaceVariant
        state is RelayState.Connecting -> "Conectando…" to MaterialTheme.colorScheme.onSurfaceVariant
        state is RelayState.Error -> "Error: ${state.message}" to MaterialTheme.colorScheme.error
        state is RelayState.NoInternet -> "Sin internet" to MaterialTheme.colorScheme.error
        else -> "Inactivo" to MaterialTheme.colorScheme.onSurfaceVariant
    }
    ListItem(
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        leadingContent = {
            IconTile(icon = if (state is RelayState.Connected) NmIcons.Cloud else NmIcons.CloudOff, tone = if (state is RelayState.Connected) IconTone.Blue else IconTone.Slate)
        },
        headlineContent = {
            Text("Relay por internet", style = MaterialTheme.typography.titleMedium)
        },
        supportingContent = {
            Column {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor,
                )
                Text(
                    text = "Lleva tus mensajes hasta contactos lejos de tu Bluetooth, " +
                        "usando un puente cifrado. El servidor no puede leer el contenido.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        trailingContent = { NeoMambiSwitch(checked = enabled, onCheckedChange = { onToggle() }) },
        modifier = Modifier.clickable { onToggle() },
    )
}

@Composable
private fun AdvancedInfoToggleRow(enabled: Boolean, onToggle: () -> Unit) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        leadingContent = {
            IconTile(icon = NmIcons.Code, tone = IconTone.Purple)
        },
        headlineContent = {
            Text("Mostrar información avanzada", style = MaterialTheme.typography.titleMedium)
        },
        supportingContent = {
            Text(
                text = "Añade un botón \"Info\" a cada mensaje con estado de entrega, " +
                    "transport usado y metadatos de debug.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = { NeoMambiSwitch(checked = enabled, onCheckedChange = { onToggle() }) },
        modifier = Modifier.clickable { onToggle() },
    )
}

@Composable
private fun NeoMambiSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    // Colores explícitos para que el track no quede blanco sobre superficie clara.
    // Checked: verde primario; Unchecked: surfaceVariant con borde outline para
    // marcar el affordance sin perder contraste en light y dark.
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            checkedBorderColor = MaterialTheme.colorScheme.primary,
            checkedIconColor = MaterialTheme.colorScheme.primary,
            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline,
            uncheckedIconColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModeSelector(current: ThemeMode, onChange: (ThemeMode) -> Unit) {
    val options = listOf(
        Triple(ThemeMode.SYSTEM, "Sistema", NmIcons.Palette),
        Triple(ThemeMode.LIGHT, "Claro", NmIcons.Sun),
        Triple(ThemeMode.DARK, "Oscuro", NmIcons.Moon),
    )
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (mode, label, icon) ->
                SegmentedButton(
                    selected = mode == current,
                    onClick = { onChange(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                ) {
                    Text(text = label)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = when (current) {
                ThemeMode.SYSTEM -> "Sigue al ajuste de tu dispositivo."
                ThemeMode.LIGHT -> "Tema claro fijo, ignora el sistema."
                ThemeMode.DARK -> "Tema oscuro fijo, ignora el sistema."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun QrActionsRow(onShareQr: () -> Unit, onScanQr: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = onShareQr,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Icon(
                imageVector = NmIcons.QrCode,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(8.dp))
            Text("Mi QR")
        }
        OutlinedButton(
            onClick = onScanQr,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(
                imageVector = NmIcons.Scan,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(8.dp))
            Text("Escanear")
        }
    }
}

@Composable
private fun HelpEntryRow(onClick: () -> Unit) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        leadingContent = {
            IconTile(icon = NmIcons.Help, tone = IconTone.Teal)
        },
        headlineContent = {
            Text(
                text = "Cómo funciona Neo Mambí Mesh Chat",
                style = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = {
            Text(
                text = "Guía completa: del primer chat a montar tu red barrial.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            Icon(
                imageVector = NmIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun LegalLinkRow(
    icon: ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit,
) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        leadingContent = {
            IconTile(icon = icon, tone = IconTone.Slate)
        },
        headlineContent = {
            Text(text = label, style = MaterialTheme.typography.titleMedium)
        },
        supportingContent = {
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            Icon(
                imageVector = NmIcons.ExternalLink,
                contentDescription = "Abrir en el navegador",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun ActionRow(label: String, description: String, onClick: () -> Unit) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        headlineContent = {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        supportingContent = {
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            Icon(
                imageVector = NmIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun DangerActionRow(label: String, description: String, onClick: () -> Unit) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        headlineContent = {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
            )
        },
        supportingContent = {
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun SectionHeader(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
    )
}

@Composable
private fun ResetDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Reiniciar identidad?") },
        text = {
            Text(
                "Esto borrará tus claves locales, conversaciones, adjuntos y contactos, " +
                    "y generará una identidad nueva. " +
                    "Quien te tenga como contacto perderá la verificación contigo y " +
                    "tendrá que volver a comprobarte. Esta acción no se puede deshacer."
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Reiniciar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
