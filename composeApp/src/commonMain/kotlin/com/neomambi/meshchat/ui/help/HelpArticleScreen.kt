// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.help

import com.neomambi.meshchat.ui.design.centeredContent
import com.neomambi.meshchat.ui.icons.ChevronLeft
import com.neomambi.meshchat.ui.design.NmTopBar
import com.neomambi.meshchat.ui.icons.ChevronRight
import com.neomambi.meshchat.ui.icons.NmIcons
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.m3.Markdown

/**
 * Artículo individual de la ayuda — renderiza el markdown de una sección
 * con tipografía Material 3 y permite navegar a la siguiente o la anterior
 * desde botones al pie. Sin estos botones la única opción es volver al
 * índice, lo que rompe la lectura corrida que solemos esperar en una guía.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpArticleScreen(
    sectionId: String,
    onBack: () -> Unit,
    onOpenSection: (sectionId: String) -> Unit,
) {
    val current = HelpContent.byId(sectionId) ?: run {
        // Sección desconocida — volvemos al índice silenciosamente.
        onBack()
        return
    }
    val all = HelpContent.sections
    val idx = all.indexOf(current).coerceAtLeast(0)
    val prev = all.getOrNull(idx - 1)
    val next = all.getOrNull(idx + 1)

    Scaffold(
        topBar = {
            NmTopBar(
                title = current.title,
                subtitle = "Ayuda",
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                // El renderer de mikepenz consume el theme M3 actual
                // (colores + tipografía), así que respeta automáticamente
                // claro/oscuro y los acentos de la app.
                Markdown(
                    content = current.content,
                )
            }
            Spacer(Modifier.height(8.dp))
            NavRow(
                prev = prev,
                next = next,
                onOpen = onOpenSection,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NavRow(
    prev: HelpSection?,
    next: HelpSection?,
    onOpen: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (prev != null) {
            OutlinedButton(
                onClick = { onOpen(prev.id) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = NmIcons.ChevronLeft,
                    contentDescription = null,
                )
                Spacer(Modifier.padding(2.dp))
                Text("Anterior")
            }
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (next != null) {
            OutlinedButton(
                onClick = { onOpen(next.id) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Siguiente")
                Spacer(Modifier.padding(2.dp))
                Icon(
                    imageVector = NmIcons.ChevronRight,
                    contentDescription = null,
                )
            }
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}
