// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neomambi.meshchat.ui.icons.Chat
import com.neomambi.meshchat.ui.icons.IconTone
import com.neomambi.meshchat.ui.icons.Nearby
import com.neomambi.meshchat.ui.icons.NmIcons
import com.neomambi.meshchat.ui.icons.Scan
import com.neomambi.meshchat.ui.icons.Settings
import neomambimeshchat.composeapp.generated.resources.Res
import neomambimeshchat.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.painterResource

/** Las pestañas de Home: barra inferior en el móvil, riel lateral en tablet y plegable abierto. */
enum class HomeTab(val label: String, val title: String, val icon: () -> ImageVector, val tone: IconTone) {
    CHATS("Chats", "Chats", { NmIcons.Chat }, IconTone.Green),
    PEERS("Cercanos", "Cerca de ti", { NmIcons.Nearby }, IconTone.Blue),
    SETTINGS("Ajustes", "Ajustes", { NmIcons.Settings }, IconTone.Slate),
}

/** Lo alto de la barra inferior, sin la barra del sistema. */
val BottomBarBody = 64.dp

/** Lo que ocupa la barra inferior encima de la barra del sistema (con la loma). */
val BottomBarHeight: Dp = BottomBarBody + BumpRise

/**
 * La barra inferior de Home, con la misma silueta que la de la app principal de Neo Mambí: pegada
 * abajo, esquinas de arriba redondeadas, raya fina, sombra suave y la loma que viaja con un
 * resorte hasta la pestaña elegida, con una rayita de su color debajo. En la esquina derecha, del
 * mismo tamaño que las pestañas, va «Escanear» para verificar a alguien por su QR.
 */
@Composable
fun HomeBottomBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    onScan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val tabs = HomeTab.entries
    val slots = tabs.size + 1
    val dash = selected.tone.tint()
    val surface = colors.surface
    val hairline = hairlineColor()

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val slot = maxWidth / slots
        fun centerOf(i: Int): Float = with(density) { (slot * (i + 0.5f)).toPx() }
        val bump = rememberBump(centerOf(tabs.indexOf(selected)))

        Box(
            Modifier
                .fillMaxWidth()
                .dockedBar(DockEdge.Bottom, surface, hairline, bump)
                // El fondo sigue por detrás de la barra de navegación del sistema.
                .navigationBarsPadding()
                .height(BottomBarHeight),
        ) {
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(BottomBarBody)
                    .drawBehind {
                        val a = bump.shown
                        if (a <= 0f) return@drawBehind
                        val w = 18.dp.toPx()
                        val h = 3.dp.toPx()
                        drawRoundRect(
                            dash.copy(alpha = a),
                            topLeft = Offset(bump.position - w / 2, size.height - 6.dp.toPx() - h),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(h / 2),
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { i, tab ->
                    BarSlot(
                        title = tab.label,
                        icon = tab.icon(),
                        tint = tab.tone.tint(),
                        selected = tab == selected,
                        near = { bump.near(centerOf(i), density) },
                        role = Role.Tab,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (tab != selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(tab)
                        },
                    )
                }
                BarSlot(
                    title = "Escanear",
                    icon = NmIcons.Scan,
                    tint = colors.onSurface,
                    selected = false,
                    near = { bump.near(centerOf(tabs.size), density) },
                    role = Role.Button,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onScan()
                    },
                )
            }
        }
    }
}

@Composable
private fun BarSlot(
    title: String,
    icon: ImageVector,
    tint: Color,
    selected: Boolean,
    near: () -> Float,
    role: Role,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val on by animateFloatAsState(if (selected) 1f else 0f, tween(220), label = "pestaña")
    val iconTint = lerp(colors.onSurfaceVariant, tint, on)
    val labelColor = lerp(colors.onSurfaceVariant, colors.onSurface, on)
    Box(
        modifier
            .fillMaxHeight()
            .semantics {
                contentDescription = title
                this.selected = selected
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = role,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 6.dp)) {
            Icon(
                imageVector = if (selected) NmIcons.active(icon) else icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        val n = near()
                        val k = 1f + 0.12f * n
                        scaleX = k
                        scaleY = k
                        translationY = -2.5.dp.toPx() * n
                    },
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                color = labelColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private val RailWidth = 92.dp
private val RailSlotHeight = 72.dp

/** Lo que ocupa el riel lateral, loma incluida. */
val RailTotalWidth: Dp = RailWidth + BumpRise

/**
 * Riel lateral para tablets, iPad y plegables abiertos: la barra inferior puesta de pie, pegada a
 * la izquierda, con el logo arriba, las pestañas debajo y «Escanear» al final.
 */
@Composable
fun HomeRail(
    selected: HomeTab?,
    onSelect: (HomeTab) -> Unit,
    onScan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val tabs = HomeTab.entries
    val dash = selected?.tone?.tint() ?: colors.primary
    val top = 96.dp
    // Debajo de la barra de estado: la loma se mide desde arriba de la pantalla.
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    fun centerOf(i: Int): Float = with(density) { (statusTop + top + RailSlotHeight * (i + 0.5f)).toPx() }
    val index = tabs.indexOf(selected)
    val bump = rememberBump(if (index >= 0) centerOf(index) else null)

    Box(
        modifier
            .fillMaxHeight()
            .width(RailTotalWidth)
            .dockedBar(DockEdge.Start, colors.surface, hairlineColor(), bump, elevation = 10.dp),
    ) {
        Column(
            Modifier
                .fillMaxHeight()
                .width(RailWidth)
                .drawBehind {
                    val a = bump.shown
                    if (a <= 0f) return@drawBehind
                    val w = 3.dp.toPx()
                    val h = 18.dp.toPx()
                    drawRoundRect(
                        dash.copy(alpha = a),
                        topLeft = Offset(size.width - 7.dp.toPx() - w, bump.position - h / 2),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(w / 2),
                    )
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(statusTop))
            Box(Modifier.height(top), contentAlignment = Alignment.Center) { RailLogo() }
            tabs.forEachIndexed { i, tab ->
                RailSlot(
                    title = tab.label,
                    icon = tab.icon(),
                    tone = tab.tone,
                    selected = tab == selected,
                    near = { bump.near(centerOf(i), density) },
                    onClick = {
                        if (tab != selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(tab)
                    },
                )
            }
            Spacer(Modifier.weight(1f))
            RailSlot(
                title = "Escanear",
                icon = NmIcons.Scan,
                tone = IconTone.Slate,
                selected = false,
                near = { 0f },
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onScan()
                },
            )
            Spacer(Modifier.height(12.dp))
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun RailLogo() {
    Box(
        Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(brandGradient()),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.logo),
                contentDescription = "Neo Mambí Mesh Chat",
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)),
            )
        }
    }
}

@Composable
private fun RailSlot(
    title: String,
    icon: ImageVector,
    tone: IconTone,
    selected: Boolean,
    near: () -> Float,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val on by animateFloatAsState(if (selected) 1f else 0f, tween(220), label = "sección")
    val tint = lerp(colors.onSurfaceVariant, tone.tint(), on)
    val labelColor = lerp(colors.onSurfaceVariant, colors.onSurface, on)
    Box(
        Modifier
            .fillMaxWidth()
            .height(RailSlotHeight)
            .semantics {
                contentDescription = title
                this.selected = selected
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(
                Modifier
                    .size(44.dp, 30.dp)
                    .graphicsLayer {
                        val n = near()
                        val k = 1f + 0.12f * n
                        scaleX = k
                        scaleY = k
                        translationX = 2.5.dp.toPx() * n
                    }
                    .clip(RoundedCornerShape(15.dp))
                    .background(tone.container().copy(alpha = tone.container().alpha * on)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) NmIcons.active(icon) else icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                title,
                color = labelColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}
