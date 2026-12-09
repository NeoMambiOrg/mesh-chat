// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Neo Mambi icons: 24-unit grid and round 2-unit strokes, all driven by the Icon tint so they
 * follow the light and dark themes. Import NmIcons and the category properties used by each screen.
 * The plain properties are outline icons, right for neutral tints (top bars, cards, lists).
 * [NmIcons.duotone] adds a soft fill of the same colour, for coloured tiles and accents (with a
 * grey tint that fill reads as a dirty background), and [NmIcons.active] is the selected variant.
 */
object NmIcons {
    private val variants = mutableMapOf<String, ImageVector>()

    /** Variante seleccionada (bottom bar, favoritos marcados…) del mismo dibujo. */
    fun active(icon: ImageVector): ImageVector = variant(icon, active = true, filled = true)

    /** Con relleno suave del mismo color: sólo con tints de color (recuadros, acentos). */
    fun duotone(icon: ImageVector): ImageVector = variant(icon, active = false, filled = true)

    private fun variant(icon: ImageVector, active: Boolean, filled: Boolean): ImageVector {
        val name = icon.name.removePrefix("NmIcons.")
        val data = sources[name] ?: return icon
        return variants.getOrPut("$name|$active|$filled") { buildIcon(name, data.first, data.second, active, filled) }
    }
}

private val sources = mutableMapOf<String, Pair<String, Boolean>>()

// Iconos de puro trazo (líneas, flechas, cruces): el relleno automático no tiene sentido en ellos.
private val strokeOnly = setOf(
    "Close", "Add", "Check", "Refresh", "SelectAll", "Share", "Pause", "Tune", "FilterList",
    "Code", "Translate", "List", "NumberedList", "More", "TrendUp", "TrendDown", "Money",
    "CurrencyExchange", "Chart", "Back", "Forward", "Up", "ChevronLeft", "ChevronRight",
    "ChevronDown", "ChevronUp", "ExternalLink", "Logout", "Reply", "Priority", "History",
    "Download", "Menu", "Activity", "Attach", "Compress",
    "Bluetooth", "BluetoothOff", "Wifi", "WifiOff", "Scan", "Nearby", "Stats", "CloudOff"
)

// Geometry adapted from Lucide (ISC) and Feather (MIT); see LICENSE.txt in this package.
internal fun nmIcon(name: String, data: String, autoMirror: Boolean = false, active: Boolean = false): ImageVector {
    sources[name] = data to autoMirror
    val isActive = active || name.endsWith("Active")
    return buildIcon(name, data, autoMirror, isActive, filled = isActive)
}

private fun buildIcon(
    name: String,
    data: String,
    autoMirror: Boolean,
    active: Boolean,
    filled: Boolean = true
): ImageVector =
    ImageVector.Builder(
        name = "NmIcons.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    ).apply {
        // El relleno es el primer subtrazo (la silueta principal) con alfa bajo; como el tint
        // del Icon usa SrcIn, conserva ese alfa y toma el color del tema.
        if (filled && name.removeSuffix("Active") !in strokeOnly) {
            addPath(
                pathData = PathParser().parsePathString(firstSubpath(data)).toNodes(),
                fill = SolidColor(Color.Black),
                fillAlpha = if (active) 0.45f else 0.22f
            )
        }
        addPath(
            pathData = PathParser().parsePathString(data).toNodes(),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = if (active) 2.25f else 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }.build()

private fun firstSubpath(data: String): String {
    val trimmed = data.trim()
    val next = trimmed.indexOfFirst(1) { it == 'M' || it == 'm' }
    return if (next < 0) trimmed else trimmed.substring(0, next)
}

private inline fun String.indexOfFirst(from: Int, predicate: (Char) -> Boolean): Int {
    for (i in from until length) if (predicate(this[i])) return i
    return -1
}
