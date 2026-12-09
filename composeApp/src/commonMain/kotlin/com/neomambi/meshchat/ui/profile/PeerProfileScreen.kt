// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.profile

import com.neomambi.meshchat.ui.design.centeredContent
import com.neomambi.meshchat.ui.design.NmTopBar
import com.neomambi.meshchat.ui.icons.NmIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neomambi.meshchat.ui.components.PeerAvatar

/** Datos preparados para la pantalla de perfil — ya formateados por la VM. */
data class PeerProfileUiModel(
    val peerIdHex: String,
    val displayName: String,
    val nickname: String?,
    val fingerprintHex: String?,
    val noisePublicKeyHex: String?,
    val isOnline: Boolean,
    val isVerified: Boolean,
    val firstSeenLabel: String?,
    val lastSeenLabel: String?,
    val messageCount: Int,
    val unreadCount: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeerProfileScreen(
    profile: PeerProfileUiModel,
    onBack: () -> Unit,
    onDeleteConversation: () -> Unit,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            NmTopBar(
                title = profile.displayName,
                subtitle = "Perfil",
                onBack = onBack,
                isSection = false,
            )
        },
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .centeredContent()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Cabecera grande con avatar + nombre + estado.
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    PeerAvatar(
                        seed = profile.peerIdHex,
                        label = profile.displayName,
                        size = 112.dp,
                        verified = profile.isVerified,
                    )
                    if (profile.isOnline) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(3.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34C759)),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (profile.isOnline) "En línea" else "Sin conexión",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (profile.isOnline) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionCard(title = "Huella criptográfica") {
                Text(
                    text = profile.fingerprintHex?.chunked(4)?.joinToString(" ") ?: "—",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Compara este código con la persona en cara a cara para " +
                        "verificar que el chat es realmente con ella y no con un " +
                        "atacante que se hace pasar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionCard(title = "Identificadores") {
                LabeledRow("Peer ID", profile.peerIdHex)
                if (profile.noisePublicKeyHex != null) {
                    LabeledRow(
                        label = "Clave pública (Noise X25519)",
                        value = profile.noisePublicKeyHex.chunked(8).joinToString(" "),
                    )
                }
                if (profile.nickname != null) {
                    LabeledRow("Nickname", profile.nickname)
                }
            }

            SectionCard(title = "Historial") {
                if (profile.firstSeenLabel != null) {
                    LabeledRow("Primera vez visto", profile.firstSeenLabel)
                }
                if (profile.lastSeenLabel != null) {
                    LabeledRow("Última actividad", profile.lastSeenLabel)
                }
                LabeledRow("Mensajes en el chat", profile.messageCount.toString())
                if (profile.unreadCount > 0) {
                    LabeledRow("Mensajes sin leer", profile.unreadCount.toString())
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Eliminar conversación", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("¿Eliminar conversación?") },
            text = {
                Text(
                    "Se borrará todo el historial con ${profile.displayName} en " +
                        "este dispositivo. La otra persona conservará su copia.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleteConversation()
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) { content() }
        }
    }
}

@Composable
private fun LabeledRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = if (label.contains("Peer") || label.contains("Clave"))
                FontFamily.Monospace else null,
        )
    }
}
