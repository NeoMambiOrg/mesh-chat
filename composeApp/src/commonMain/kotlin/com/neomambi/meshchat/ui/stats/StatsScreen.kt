// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.stats

import com.neomambi.meshchat.ui.design.centeredContent
import com.neomambi.meshchat.ui.design.NmTopBar
import com.neomambi.meshchat.ui.icons.NmIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Datos de stats listos para mostrar. La VM hace el formateo de unidades. */
data class StatsUiModel(
    val packetsReceived: Long,
    val packetsSent: Long,
    val bytesReceived: String,
    val bytesSent: String,
    val messagesDecrypted: Long,
    val peersSeenLifetime: Long,
    val sessionDuration: String,
    /** Cantidad de peers Neo Mambí visibles (otros usuarios) ahora. */
    val currentlyConnectedCount: Int = 0,
    /** Enlaces BLE activos a NIVEL de transporte. Suele coincidir con
     *  [currentlyConnectedCount]; pueden divergir transitoriamente mientras
     *  un peer está conectado pero todavía no anunció (o ya hizo LEAVE). */
    val bleLinkCount: Int = 0,
    /** Conteo de mensajes enviados por destinatario (incluye desconectados). */
    val perPeerStats: List<PeerMessageStats> = emptyList(),
)

/** Stats por destinatario para el panel "Mensajes por chat". */
data class PeerMessageStats(
    val peerIdHex: String,
    val nickname: String,
    /** Total de mensajes outgoing (cualquier estado: queued/sent/delivered/read/failed). */
    val sentCount: Int,
    /** Mensajes con ack DELIVERED o READ (entregados confirmadamente al peer). */
    val deliveredCount: Int,
    /** Mensajes que aún están en cola sin haber sido enviados. */
    val queuedCount: Int,
    /** True si el peer está directamente conectado en este momento. */
    val isCurrentlyConnected: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    stats: StatsUiModel,
    onBack: () -> Unit,
    onReset: () -> Unit,
) {
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            NmTopBar(
                title = "Estadísticas de mesh",
                subtitle = "Lo que pasa por tu teléfono",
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
            Text(
                text = "Resumen de la actividad de tu nodo en la red mesh desde " +
                    "que comenzaste a usar la app. Tu dispositivo contribuye " +
                    "retransmitiendo paquetes ajenos cuando hay peers " +
                    "intermedios — esto es lo que hace que la mesh funcione " +
                    "sin servidores.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            StatsCard(title = "Conexiones ahora") {
                StatRow(
                    "Enlaces BLE activos",
                    stats.bleLinkCount.toString(),
                )
                StatRow(
                    "Peers Neo Mambí visibles",
                    stats.currentlyConnectedCount.toString(),
                )
                Text(
                    text = when {
                        stats.bleLinkCount == 0 ->
                            "Ninguna conexión BLE activa. Encendé el mesh y acercate a otro dispositivo."
                        stats.currentlyConnectedCount == 0 ->
                            "Hay un dispositivo cerca pero todavía no anunció su identidad. " +
                                "En unos segundos debería aparecer acá."
                        else ->
                            "Cada peer es otro usuario Neo Mambí al alcance del Bluetooth."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (stats.perPeerStats.isNotEmpty()) {
                StatsCard(title = "Mensajes enviados por chat") {
                    stats.perPeerStats.forEachIndexed { idx, p ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            )
                        }
                        PeerStatsRow(p)
                    }
                }
            }

            StatsCard(title = "Tráfico tuyo") {
                StatRow("Paquetes enviados", stats.packetsSent.toString())
                StatRow("Bytes enviados", stats.bytesSent)
                StatRow("Paquetes recibidos", stats.packetsReceived.toString())
                StatRow("Bytes recibidos", stats.bytesReceived)
            }
            StatsCard(title = "Privados cifrados") {
                StatRow("Mensajes descifrados con Noise", stats.messagesDecrypted.toString())
            }
            StatsCard(title = "Red") {
                StatRow("Peers únicos vistos", stats.peersSeenLifetime.toString())
                StatRow("Sesión actual", stats.sessionDuration)
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Reiniciar contadores", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("¿Reiniciar estadísticas?") },
            text = { Text("Los contadores volverán a cero. No afecta tus chats ni tus mensajes.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onReset()
                }) { Text("Reiniciar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun StatsCard(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
private fun PeerStatsRow(p: PeerMessageStats) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (p.isCurrentlyConnected) Color(0xFF1FBA66)
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        ),
                )
                Text(
                    text = p.nickname,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                )
            }
            Text(
                text = "${p.sentCount} env",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
            )
        }
        Text(
            text = buildString {
                append("entregados: ${p.deliveredCount}/${p.sentCount}")
                if (p.queuedCount > 0) append(" · en cola: ${p.queuedCount}")
                if (!p.isCurrentlyConnected) append(" · no conectado")
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
        )
    }
}
