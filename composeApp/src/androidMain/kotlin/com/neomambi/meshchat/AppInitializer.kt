// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import com.mmk.kmpnotifier.KMPNotifier
import com.mmk.kmpnotifier.notification.PayloadData
import com.neomambi.freedom.mesh.platform.Logger

object AppInitializer {
    fun onApplicationStart() {
        onApplicationStartPlatformSpecific()

        // Eventos compartidos de notificaciones. El enrutado real de un tap
        // (abrir la conversación del peer) lo hace el listener que registra
        // AppContainer; aquí solo dejamos rastro para diagnóstico.
        //
        // kmpnotifier 2.x moved push events (token, payloads) to a separate
        // `PushListener` module. This app is offline and uses no push
        // service, so it only listens to the shared events.
        KMPNotifier.addListener(object : KMPNotifier.Listener {
            override fun onNotificationClicked(data: PayloadData) {
                Logger.debug(TAG, "notification clicked: $data")
            }
        })
    }

    private const val TAG = "AppInitializer"
}
