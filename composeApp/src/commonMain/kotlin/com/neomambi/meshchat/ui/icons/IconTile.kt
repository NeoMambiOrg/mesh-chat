// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tonos de acento para iconos de secciones y opciones. Cada uno tiene una versión para tema
 * claro (saturada, con contraste sobre blanco) y otra para oscuro (más luminosa, sin deslumbrar).
 */
enum class IconTone(private val light: Color, private val dark: Color) {
    Blue(Color(0xFF1D5FD6), Color(0xFF8AB4FF)),
    Indigo(Color(0xFF4351C9), Color(0xFFA9B4FF)),
    Purple(Color(0xFF7E3FD1), Color(0xFFC9A6FF)),
    Pink(Color(0xFFC2185B), Color(0xFFFF8FB8)),
    Red(Color(0xFFD32F2F), Color(0xFFFF8A80)),
    Orange(Color(0xFFE0631D), Color(0xFFFFAB7A)),
    Amber(Color(0xFFB86E00), Color(0xFFFFC266)),
    Green(Color(0xFF1E8E4E), Color(0xFF7BD6A0)),
    Teal(Color(0xFF00897B), Color(0xFF6FDDD0)),
    Slate(Color(0xFF52667A), Color(0xFFB4C4D4));

    @Composable
    fun tint(): Color = if (isDarkSurface()) dark else light

    @Composable
    fun container(): Color = if (isDarkSurface()) dark.copy(alpha = 0.18f) else light.copy(alpha = 0.11f)

    companion object
}

@Composable
private fun isDarkSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

/** Icono dentro de un recuadro redondeado del color de su [tone]. */
@Composable
fun IconTile(
    icon: ImageVector,
    tone: IconTone,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 22.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(tone.container(), RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = NmIcons.duotone(icon),
            contentDescription = null,
            tint = tone.tint(),
            modifier = Modifier.size(iconSize)
        )
    }
}
