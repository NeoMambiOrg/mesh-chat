// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.peers

import com.neomambi.meshchat.ui.icons.Bluetooth
import com.neomambi.meshchat.ui.icons.BluetoothOff
import com.neomambi.meshchat.ui.icons.Nearby
import com.neomambi.meshchat.ui.icons.NmIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

data class PeerUiModel(
    val peerId: String,
    val nickname: String,
    val isConnectedDirectly: Boolean,
    val hopDistance: Int?,
    val signalStrength: SignalStrength,
)

enum class SignalStrength { STRONG, MEDIUM, WEAK }

@Composable
fun PeersScreen(
    peers: List<PeerUiModel>,
    isScanning: Boolean,
    meshActive: Boolean,
    hasBluetooth: Boolean = true,
    onToggleMesh: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onPeerClicked: (String) -> Unit = {},
) {
    // Cuando la mesh está apagada: tarjeta grande centrada con CTA grande, ningún
    // listado debajo. Al activarla, el banner se reduce a un strip arriba y aparece
    // el resto (peers o estado vacío de "buscando"). UX requerido: al encender
    // "que se pase arriba".
    if (!meshActive) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = NmIcons.BluetoothOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp),
                )
            }
            Spacer(Modifier.size(20.dp))
            Text(
                text = "Mesh apagada",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.size(8.dp))
            Text(
                text = if (hasBluetooth)
                    "Actívala para descubrir dispositivos cercanos y enviar mensajes sin internet."
                else
                    "Enciende el Bluetooth del sistema para poder activar la mesh.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (hasBluetooth) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.error,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.size(24.dp))
            Button(
                onClick = onToggleMesh,
                enabled = hasBluetooth,
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
            ) {
                Icon(
                    imageVector = NmIcons.Bluetooth,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.size(10.dp))
                Text("Encender mesh", style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }

    // Mesh ACTIVA: strip compacto arriba + lista debajo.
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
    ) {
        MeshActiveStrip(onTurnOff = onToggleMesh)
        if (peers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(horizontal = 32.dp),
                ) {
                    Icon(
                        imageVector = NmIcons.Nearby,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp),
                    )
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp,
                        )
                    }
                    Text(
                        text = "Buscando dispositivos cercanos…",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Text(
                        text = "Cuando alguien con la app esté en tu rango Bluetooth " +
                            "(~10–30 m), aparecerá aquí. Sin internet, sin servidores.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
            return
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(peers, key = { it.peerId }) { peer ->
                PeerRow(peer = peer, onClick = { onPeerClicked(peer.peerId) })
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(start = 80.dp),
                )
            }
        }
    }
}

@Composable
private fun MeshActiveStrip(onTurnOff: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = NmIcons.Bluetooth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mesh activa",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "Buscando y compartiendo cerca tuyo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            OutlinedButton(
                onClick = onTurnOff,
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Text("Apagar", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun PeerRow(peer: PeerUiModel, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        leadingContent = {
            com.neomambi.meshchat.ui.components.PeerAvatar(
                seed = peer.peerId,
                label = peer.nickname.ifBlank { peer.peerId },
                size = 56.dp,
            )
        },
        headlineContent = {
            Text(
                text = peer.nickname.ifBlank { peer.peerId.take(8) },
                style = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = {
            val description = when {
                peer.isConnectedDirectly -> "Conexión directa"
                peer.hopDistance != null -> "A ${peer.hopDistance} salto${if (peer.hopDistance > 1) "s" else ""}"
                else -> "Visible recientemente"
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = { SignalIndicator(strength = peer.signalStrength) },
    )
}

@Composable
private fun SignalIndicator(strength: SignalStrength) {
    val bars = when (strength) {
        SignalStrength.STRONG -> 3
        SignalStrength.MEDIUM -> 2
        SignalStrength.WEAK -> 1
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        for (i in 1..3) {
            val active = i <= bars
            val height = (4 * i).dp
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
            ) {
                Box(modifier = Modifier.size(width = 4.dp, height = height))
            }
        }
    }
}
