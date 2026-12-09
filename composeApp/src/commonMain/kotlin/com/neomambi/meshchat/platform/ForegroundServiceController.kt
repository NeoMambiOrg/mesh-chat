// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import kotlinx.coroutines.flow.StateFlow

/**
 * Controla el ciclo de vida del foreground service Android. En iOS es no-op:
 * la continuidad se delega a los background modes BLE configurados en Info.plist.
 */
interface ForegroundServiceController {
    val isRunning: StateFlow<Boolean>
    fun start()
    fun stop()
}

expect class ForegroundServiceControllerFactory() {
    fun create(): ForegroundServiceController
}
