// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import com.mmk.kmpnotifier.KMPNotifier
import com.mmk.kmpnotifier.local.LocalNotifications
import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration

internal fun onApplicationStartPlatformSpecific() {
    // kmpnotifier 2.x: solo la extensión de notificaciones locales — la app es
    // offline y no recibe push.
    KMPNotifier.initialize(
        configuration = NotificationPlatformConfiguration.Android(
            notificationIconResId = R.mipmap.ic_launcher,
            showPushNotification = true,
        ),
        LocalNotifications,
    )
}