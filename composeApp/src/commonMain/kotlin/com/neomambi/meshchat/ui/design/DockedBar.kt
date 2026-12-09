// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sqrt

/*
 * La silueta de las barras de Neo Mambí: una superficie pegada a un borde de la pantalla, con
 * las esquinas del lado libre redondeadas, una raya fina en ese borde, sombra suave y una
 * «loma» (campana sin esquinas) que señala el elemento activo y viaja con un resorte.
 *
 * Es la misma geometría que la barra inferior de la app principal (HomeBottomBar), para que IA
 * Chat se reconozca como parte del mismo ecosistema.
 */

/** Lo que sube la loma, su media anchura y hasta dónde hace crecer los iconos cercanos. */
val BumpRise = 6.dp
val BumpHalf = 30.dp
val BumpReach = 40.dp

/** Las esquinas del lado libre de la barra. */
val BarCorner = 22.dp

private val BarShadow = Color(0x33000000)

/** Dónde está la loma ([at], px sobre el eje de la barra) y cuánto se ve ([shown]). */
class Bump internal constructor(
    private val at: Animatable<Float, *>,
    private val visible: State<Float>,
) {
    val position: Float get() = at.value
    val shown: Float get() = visible.value

    /** 0 lejos, 1 justo debajo de la loma: el icono de [center] (px) crece con ella. */
    fun near(center: Float, density: Density): Float {
        val reach = with(density) { BumpReach.toPx() }
        return (1f - abs(at.value - center) / reach).coerceIn(0f, 1f) * visible.value
    }
}

/** La loma va a [target] (px) con un resorte; con null se esconde. */
@Composable
fun rememberBump(target: Float?): Bump {
    val at = remember { Animatable(target ?: 0f) }
    val shown = animateFloatAsState(if (target != null) 1f else 0f, tween(180), label = "loma")
    LaunchedEffect(target) {
        if (target != null) at.animateTo(target, spring(dampingRatio = 0.78f, stiffness = 360f))
    }
    return remember(at, shown) { Bump(at, shown) }
}

/** De qué borde de la pantalla cuelga la barra. */
enum class DockEdge { Bottom, Start }

/**
 * Silueta de una barra pegada a [edge]: el borde libre queda a [inset] del límite de la caja (el
 * hueco donde sube la loma), con esquinas de [corner] y la loma en [bumpAt] (px a lo largo de la
 * barra), que sube [bumpRise] px y ocupa [bumpHalf] px a cada lado.
 */
class DockedBarShape(
    private val edge: DockEdge,
    private val inset: Dp,
    private val corner: Dp,
    private val bumpAt: Float,
    private val bumpRise: Float,
    private val bumpHalf: Float,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(path(size, density, closed = true))

    /** El contorno; sin [closed], sólo el borde libre (el que lleva la raya fina). */
    fun path(size: Size, density: Density, closed: Boolean): Path = with(density) {
        // Se calcula como si la barra estuviera abajo: «largo» es el eje de la barra y «alto» lo
        // que mide hacia dentro de la pantalla. Para la barra lateral se giran las coordenadas.
        val long = if (edge == DockEdge.Bottom) size.width else size.height
        val deep = if (edge == DockEdge.Bottom) size.height else size.width
        val t = inset.toPx()
        val r = corner.toPx().coerceAtMost((deep - t) / 2)
        val p = Path()
        fun point(a: Float, b: Float, move: Boolean = false) {
            // a: a lo largo de la barra; b: desde el borde libre hacia el pegado.
            val x = if (edge == DockEdge.Bottom) a else deep - b
            val y = if (edge == DockEdge.Bottom) b else a
            if (move) p.moveTo(x, y) else p.lineTo(x, y)
        }
        point(0f, t + r, move = true)
        val step = 1.5.dp.toPx()
        var a = 0f
        while (a < long) {
            a = (a + step).coerceAtMost(long)
            val fromEnd = min(a, long - a)
            val drop = if (fromEnd >= r) 0f else r - sqrt(r * r - (r - fromEnd) * (r - fromEnd))
            val lift = if (bumpRise > 0f) bumpRise * bell((a - bumpAt) / bumpHalf) else 0f
            point(a, t + drop - lift * (1f - drop / r.coerceAtLeast(1f)).coerceIn(0f, 1f))
        }
        if (!closed) return p
        point(long, deep)
        point(0f, deep)
        p.close()
        p
    }

    private fun bell(x: Float): Float {
        val a = abs(x)
        return if (a >= 1f) 0f else (1f + cos(PI.toFloat() * a)) / 2f
    }
}

/**
 * Pinta el fondo de una barra acoplada (superficie, raya fina en el borde libre y sombra) con la
 * loma de [bump]. Si [bump] es null la barra va lisa.
 */
fun Modifier.dockedBar(
    edge: DockEdge,
    surface: Color,
    hairline: Color,
    bump: Bump? = null,
    inset: Dp = BumpRise,
    corner: Dp = BarCorner,
    elevation: Dp = 16.dp,
): Modifier = this
    .graphicsLayer {
        shape = DockedBarShape(
            edge, inset, corner,
            bump?.position ?: 0f, (bump?.shown ?: 0f) * BumpRise.toPx(), BumpHalf.toPx(),
        )
        shadowElevation = elevation.toPx()
        ambientShadowColor = BarShadow
        spotShadowColor = BarShadow
        clip = false
    }
    .drawBehind {
        val shape = DockedBarShape(
            edge, inset, corner,
            bump?.position ?: 0f, (bump?.shown ?: 0f) * BumpRise.toPx(), BumpHalf.toPx(),
        )
        drawPath(shape.path(size, this, closed = true), surface)
        drawPath(shape.path(size, this, closed = false), hairline, style = Stroke(1.dp.toPx()))
    }
