// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.components

import com.neomambi.meshchat.ui.icons.Verified
import com.neomambi.meshchat.ui.icons.NmIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Avatar circular generado a partir del nombre o ID del peer.
 * Coloreado deterministícamente a partir de un hash del seed para que el mismo
 * peer tenga siempre el mismo avatar en cada dispositivo.
 */
@Composable
fun PeerAvatar(
    seed: String,
    label: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    /**
     * Si `true`, dibuja una palomita verde de "contacto verificado cara-a-cara"
     * superpuesta en la parte inferior-derecha del avatar. La verificación se
     * persiste en [com.neomambi.meshchat.data.ContactKeyStore] al escanear
     * el QR del contacto.
     */
    verified: Boolean = false,
) {
    val color = remember(seed) { deterministicColor(seed) }
    val initials = remember(label) { initialsOf(label) }
    Box(modifier = modifier.size(size), contentAlignment = Alignment.BottomEnd) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = (size.value * 0.4f).sp,
            )
        }
        if (verified) {
            // Badge ~ 36% del avatar, sobre fondo del propio surface para
            // que el borde del check no se mezcle con el círculo del avatar.
            val badgeSize = (size.value * 0.36f).dp
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding((badgeSize.value * 0.06f).dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = NmIcons.Verified,
                    contentDescription = "Contacto verificado",
                    tint = Color(0xFF1FBA66), // verde "verified", consistente claro/oscuro
                    modifier = Modifier.size(badgeSize),
                )
            }
        }
    }
}

private fun initialsOf(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "?"
    val parts = trimmed.split(" ", "·", "-").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
        else -> parts.first().take(2).uppercase()
    }
}

private fun deterministicColor(seed: String): Color {
    // Hash sencillo y estable: cada peer se mapea a un Color HSL distinto.
    var h = 0
    for (c in seed) h = (h * 31 + c.code) and 0xFFFFFF
    val hue = (h % 360).toFloat()
    return hslToColor(hue, saturation = 0.58f, lightness = 0.42f)
}

private fun hslToColor(h: Float, saturation: Float, lightness: Float): Color {
    val c = (1f - kotlin.math.abs(2f * lightness - 1f)) * saturation
    val hh = h / 60f
    val x = c * (1f - kotlin.math.abs(hh % 2f - 1f))
    val (r, g, b) = when {
        hh < 1f -> Triple(c, x, 0f)
        hh < 2f -> Triple(x, c, 0f)
        hh < 3f -> Triple(0f, c, x)
        hh < 4f -> Triple(0f, x, c)
        hh < 5f -> Triple(x, 0f, c)
        else    -> Triple(c, 0f, x)
    }
    val m = lightness - c / 2f
    return Color(
        red = (r + m).coerceIn(0f, 1f),
        green = (g + m).coerceIn(0f, 1f),
        blue = (b + m).coerceIn(0f, 1f),
    )
}
