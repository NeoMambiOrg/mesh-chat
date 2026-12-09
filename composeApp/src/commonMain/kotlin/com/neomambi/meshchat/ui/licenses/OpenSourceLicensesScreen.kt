// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.licenses

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neomambi.meshchat.ui.design.NmTopBar
import com.neomambi.meshchat.ui.design.centeredContent

/**
 * Atribución y licencias de terceros, legibles sin conexión. Los textos van
 * compilados en la app ([LicenseTexts]) para que viajen en cada APK/IPA.
 *
 * Mirrors `THIRD_PARTY_LICENSES.md` and `CREDITS.md`; keep them in sync.
 */
@Composable
fun OpenSourceLicensesScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            NmTopBar(
                title = "Licencias de código abierto",
                subtitle = "Software de terceros en Neo Mambí Mesh Chat",
                onBack = onBack,
                isSection = false,
            )
        },
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .centeredContent(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(OpenSourceNotices.entries, key = { it.name }) { entry ->
                NoticeCard(entry)
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

internal class NoticeEntry(
    val name: String,
    val licence: String,
    val description: String,
    val text: String? = null,
)

internal object OpenSourceNotices {
    val entries: List<NoticeEntry> = listOf(
        NoticeEntry(
            name = "Mesh Chat",
            licence = "GNU General Public License v3.0 o posterior",
            description = "Esta app es software libre: github.com/NeoMambiOrg/mesh-chat. " +
                "Puedes redistribuirla y modificarla bajo los términos de la GPL v3 o posterior.",
            text = LicenseTexts.GPL_3_0,
        ),
        NoticeEntry(
            name = "Freedom Mesh SDK",
            licence = "GNU General Public License v3.0 o posterior",
            description = "github.com/NeoMambiOrg/freedom-mesh. Red mesh por Bluetooth, sesiones " +
                "Noise, identidad y relay por internet que usa esta app.",
        ),
        NoticeEntry(
            name = "bitchat (iOS)",
            licence = "The Unlicense",
            description = "github.com/permissionlesstech/bitchat. El diseño de la red mesh y el " +
                "formato binario de los paquetes se reimplementaron tomando como referencia el " +
                "código de bitchat para iOS, y se adaptaron varios cambios de seguridad suyos.",
            text = LicenseTexts.UNLICENSE_BITCHAT,
        ),
        NoticeEntry(
            name = "bitchat-android",
            licence = "GNU General Public License v3.0",
            description = "github.com/permissionlesstech/bitchat-android. Su código se usó como " +
                "referencia y varios de sus cambios (fragments, sincronización, filtros GCS, " +
                "reinicio de identidad, reglas de copia de seguridad y de R8) se adaptaron en " +
                "esta app. El detalle está en CREDITS.md del código fuente.",
            text = LicenseTexts.GPL_3_0,
        ),
        NoticeEntry(
            name = "Lucide Icons y Feather Icons",
            licence = "ISC / MIT",
            description = "Geometría de iconos adaptada.",
            text = LicenseTexts.ICONS,
        ),
        NoticeEntry(
            name = "TweetNaCl",
            licence = "Dominio público",
            description = "Daniel J. Bernstein y otros. Portado a Kotlin para X25519 y Ed25519.",
        ),
        NoticeEntry(
            name = "Kotlin, kotlinx, Compose Multiplatform, AndroidX (incluido CameraX), Ktor, " +
                "Coil, multiplatform-settings, cryptography-kotlin, Tink, ZXing, " +
                "multiplatform-markdown-renderer, kmpnotifier",
            licence = "Apache License 2.0",
            description = "apache.org/licenses/LICENSE-2.0",
        ),
        NoticeEntry(
            name = "FileKit, QRose",
            licence = "MIT",
            description = "Selección de archivos y generación de códigos QR.",
        ),
    )

    /**
     * Ni bitchat ni sus autores están afiliados a Neo Mambí ni respaldan esta app.
     * Se muestra al pie de cada entrada de bitchat.
     */
    const val NO_ENDORSEMENT: String =
        "bitchat es un proyecto independiente: no está afiliado a Neo Mambí ni respalda esta app."
}

@Composable
private fun NoticeCard(entry: NoticeEntry) {
    var expanded by remember(entry.name) { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (entry.text != null) it.clickable { expanded = !expanded } else it },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = entry.licence,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = entry.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (entry.name.startsWith("bitchat")) {
                Text(
                    text = OpenSourceNotices.NO_ENDORSEMENT,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (entry.text != null) {
                Text(
                    text = if (expanded) "Ocultar el texto de la licencia" else "Ver el texto de la licencia",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (expanded) {
                    Text(
                        text = entry.text,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
