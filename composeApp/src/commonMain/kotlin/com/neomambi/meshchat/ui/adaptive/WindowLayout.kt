// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.adaptive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Clases de ancho de Material 3: móvil (< 600), tablet vertical / plegable abierto
 * (600–839) y tablet horizontal o pantallas grandes (≥ 840).
 */
enum class WindowWidthClass { Compact, Medium, Expanded }

fun widthClassFor(width: Dp): WindowWidthClass = when {
    width < 600.dp -> WindowWidthClass.Compact
    width < 840.dp -> WindowWidthClass.Medium
    else -> WindowWidthClass.Expanded
}

/**
 * Bisagra de un plegable, en dp y en coordenadas de la ventana. [isSeparating] es
 * true cuando parte el contenido en dos (pantalla doble, o plegable a medio abrir):
 * entonces nada interactivo debería quedar debajo.
 */
@Immutable
data class Hinge(
    val left: Dp,
    val top: Dp,
    val right: Dp,
    val bottom: Dp,
    val isVertical: Boolean,
    val isSeparating: Boolean,
    val isHalfOpened: Boolean,
) {
    /** La misma bisagra vista desde un contenido que empieza [dx] más a la derecha. */
    fun shiftedLeftBy(dx: Dp): Hinge = copy(left = left - dx, right = right - dx)
}

@Immutable
data class WindowLayoutInfo(
    val width: Dp,
    val height: Dp,
    val hinge: Hinge? = null,
) {
    val widthClass: WindowWidthClass get() = widthClassFor(width)

    /** Barra lateral en vez de la inferior a partir de tablet vertical / plegable abierto. */
    val useNavigationRail: Boolean get() = widthClass != WindowWidthClass.Compact

    companion object {
        val Phone = WindowLayoutInfo(width = 400.dp, height = 800.dp)
    }
}

val LocalWindowLayout = compositionLocalOf { WindowLayoutInfo.Phone }

/**
 * Mide la ventana (cambia al girar, plegar/desplegar o en Split View del iPad) y la
 * publica en [LocalWindowLayout] para todo el árbol.
 *
 * Las zonas seguras laterales (cámara y barra de estado en vertical de la pantalla
 * interior del iPhone Duo, recortes de Android en horizontal) se dejan libres aquí,
 * una sola vez. La clase de ancho se calcula con la ventana entera, como Material 3;
 * la bisagra se pasa a coordenadas del contenido para que los paneles caigan en el
 * pliegue.
 */
@Composable
fun ProvideWindowLayout(content: @Composable () -> Unit) {
    val hinge = rememberHinge()
    val sideInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
    val leftInset = sideInsets.asPaddingValues().calculateLeftPadding(LocalLayoutDirection.current)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val info = remember(maxWidth, maxHeight, hinge, leftInset) {
            WindowLayoutInfo(width = maxWidth, height = maxHeight, hinge = hinge?.shiftedLeftBy(leftInset))
        }
        CompositionLocalProvider(LocalWindowLayout provides info) {
            Box(Modifier.fillMaxSize().windowInsetsPadding(sideInsets)) {
                content()
            }
        }
    }
}

/** false cuando Home muestra la barra lateral: no hay barra inferior que esquivar. */
val LocalBottomBarVisible = compositionLocalOf { true }

/**
 * Hueco que una pestaña de Home deja al final para que la barra inferior no tape su
 * contenido; 0 con la barra lateral.
 */
@Composable
fun bottomBarPadding(phonePadding: Dp): Dp =
    if (LocalBottomBarVisible.current) phonePadding else 0.dp

/** Bisagra actual del dispositivo, o null si no es plegable (o es iOS). */
@Composable
internal expect fun rememberHinge(): Hinge?
