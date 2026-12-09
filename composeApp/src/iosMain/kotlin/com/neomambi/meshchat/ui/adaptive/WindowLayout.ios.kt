// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Puente con Swift para la bisagra del iPhone Duo (iOS 27.1). `FoldAwareHostController`
 * lee el pliegue con `UIHingeInteraction` y `reservedRegions(kind: .division)` y lo
 * publica aquí en puntos de la vista raíz, que en Compose son dp.
 * En iPhone e iPad sin bisagra nunca se llama y queda en null.
 */
object IosHingeHost {
    private val _hinge = MutableStateFlow<Hinge?>(null)
    val hinge: StateFlow<Hinge?> = _hinge

    fun update(
        left: Double,
        top: Double,
        right: Double,
        bottom: Double,
        isVertical: Boolean,
        isSeparating: Boolean,
        isHalfOpened: Boolean,
    ) {
        _hinge.value = Hinge(
            left = left.dp,
            top = top.dp,
            right = right.dp,
            bottom = bottom.dp,
            isVertical = isVertical,
            isSeparating = isSeparating,
            isHalfOpened = isHalfOpened,
        )
    }

    /** Pantalla exterior, dispositivo cerrado o sin bisagra. */
    fun clear() {
        _hinge.value = null
    }
}

@Composable
internal actual fun rememberHinge(): Hinge? {
    val hinge by IosHingeHost.hinge.collectAsState()
    return hinge
}
