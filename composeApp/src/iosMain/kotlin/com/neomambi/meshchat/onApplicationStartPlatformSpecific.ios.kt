// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import com.mmk.kmpnotifier.KMPNotifier
import com.mmk.kmpnotifier.local.LocalNotifications
import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration

/**
 * Inicialización temprana específica de iOS. Se llama desde
 * [MainViewController] antes de montar la UI Compose.
 */
internal fun onApplicationStartPlatformSpecific() {
    // Inicialización de kmpnotifier para iOS — usa UNUserNotificationCenter
    // por debajo. La librería ya pide permiso de notificaciones al usuario
    // la primera vez que se intenta mostrar una notif local; igualmente
    // disparamos un request explícito desde `MeshStateViewModel.startMesh`.
    if (ScreenshotMode.enabled) return
    KMPNotifier.initialize(
        configuration = NotificationPlatformConfiguration.Ios(
            showPushNotification = true,
            askNotificationPermissionOnStart = !ScreenshotMode.enabled,
        ),
        // Solo la extensión local: sin push, la app es offline. Pasarla aquí
        // (y no dejar que se instale perezosamente) es lo que garantiza que el
        // delegate de UNUserNotificationCenter esté listo para los taps en
        // notificaciones que abren la app desde cero.
        LocalNotifications,
    )
}
