// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private class AndroidForegroundServiceController(
    private val context: Context,
) : ForegroundServiceController {

    private val _running = MutableStateFlow(false)
    override val isRunning: StateFlow<Boolean> = _running.asStateFlow()

    override fun start() {
        val intent = Intent(context, MeshForegroundService::class.java)
        ContextCompat.startForegroundService(context, intent)
        _running.value = true
    }

    override fun stop() {
        context.stopService(Intent(context, MeshForegroundService::class.java))
        _running.value = false
    }
}

actual class ForegroundServiceControllerFactory {
    actual fun create(): ForegroundServiceController =
        AndroidForegroundServiceController(AndroidContextHolder.context)
}
