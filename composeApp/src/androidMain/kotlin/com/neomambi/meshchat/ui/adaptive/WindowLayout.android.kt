// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.adaptive

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

/**
 * Sigue la bisagra con Jetpack WindowManager. El flujo emite al plegar/desplegar o
 * cambiar de postura; en móviles y tablets normales nunca trae un FoldingFeature.
 */
@Composable
internal actual fun rememberHinge(): Hinge? {
    val activity = LocalActivity.current ?: return null
    val density = LocalDensity.current
    var hinge by remember(activity) { mutableStateOf<Hinge?>(null) }

    LaunchedEffect(activity, density) {
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .collect { layoutInfo ->
                val fold = layoutInfo.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
                hinge = fold?.let {
                    with(density) {
                        Hinge(
                            left = it.bounds.left.toDp(),
                            top = it.bounds.top.toDp(),
                            right = it.bounds.right.toDp(),
                            bottom = it.bounds.bottom.toDp(),
                            isVertical = it.orientation == FoldingFeature.Orientation.VERTICAL,
                            isSeparating = it.isSeparating,
                            isHalfOpened = it.state == FoldingFeature.State.HALF_OPENED,
                        )
                    }
                }
            }
    }
    return hinge
}
