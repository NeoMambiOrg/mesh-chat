// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui

import androidx.compose.runtime.Composable

/**
 * Wrapper multiplatform del back-handler de sistema.
 *
 *  - Android: delega en `androidx.activity.compose.BackHandler`, que
 *    intercepta el botón/gesto de back nativo.
 *  - iOS: no-op. iOS no tiene un back de sistema global — la navegación
 *    se hace con swipe-from-edge gestionado por UINavigationController
 *    (que aquí no usamos) o por nuestros propios botones de "←" en las
 *    pantallas internas. La navegación entre tabs (Stats→Settings→Chats)
 *    en iOS se ejerce tocando la barra inferior, no hay back físico.
 */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
