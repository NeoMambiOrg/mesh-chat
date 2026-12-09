// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import com.neomambi.meshchat.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * En iOS no hay foreground service: la continuidad en background la garantizan
 * los background modes `bluetooth-central` y `bluetooth-peripheral` declarados
 * en `Info.plist`. Pero aún tenemos que *arrancar* manualmente los drivers BLE
 * y el `MeshService` — el equivalente al `MeshForegroundService` de Android.
 *
 * Este controller hace exactamente eso: cuando la UI llama `start()`, lanza
 * el transport (scan + advertise) y la mesh; en `stop()` los detiene.
 */
private class IosForegroundServiceController : ForegroundServiceController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var startJob: Job? = null

    private val _running = MutableStateFlow(false)
    override val isRunning: StateFlow<Boolean> = _running.asStateFlow()

    override fun start() {
        if (_running.value) return
        _running.value = true
        if (com.neomambi.meshchat.ScreenshotMode.enabled) return
        startJob = scope.launch {
            val container = AppContainer.current
            container.bleTransport.start()
            container.meshService.start()
            container.meshService.announceSelf()
        }
    }

    override fun stop() {
        if (!_running.value) return
        _running.value = false
        startJob?.cancel()
        startJob = null
        scope.launch {
            val container = AppContainer.current
            container.meshService.stop()
            container.bleTransport.stop()
        }
    }
}

actual class ForegroundServiceControllerFactory {
    actual fun create(): ForegroundServiceController = IosForegroundServiceController()
}
