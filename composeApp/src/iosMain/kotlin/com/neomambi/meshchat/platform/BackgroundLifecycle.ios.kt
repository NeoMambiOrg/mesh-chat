// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplicationDidEnterBackgroundNotification
import platform.UIKit.UIApplicationWillEnterForegroundNotification

private class IosBackgroundLifecycle : BackgroundLifecycle {

    private val _state = MutableStateFlow(AppLifecycleState.FOREGROUND)
    override val state: StateFlow<AppLifecycleState> = _state.asStateFlow()

    init {
        val nc = NSNotificationCenter.defaultCenter
        nc.addObserverForName(
            name = UIApplicationDidEnterBackgroundNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
            usingBlock = { _state.value = AppLifecycleState.BACKGROUND }
        )
        nc.addObserverForName(
            name = UIApplicationWillEnterForegroundNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
            usingBlock = { _state.value = AppLifecycleState.FOREGROUND }
        )
    }
}

actual class BackgroundLifecycleFactory {
    actual fun create(): BackgroundLifecycle = IosBackgroundLifecycle()
}
