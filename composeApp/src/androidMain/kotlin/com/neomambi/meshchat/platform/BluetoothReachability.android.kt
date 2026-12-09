// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación Android: combina un snapshot inicial vía
 * `BluetoothAdapter.isEnabled` con un BroadcastReceiver para
 * `BluetoothAdapter.ACTION_STATE_CHANGED`, que dispara con los estados
 * `STATE_ON` / `STATE_OFF` / `STATE_TURNING_ON` / `STATE_TURNING_OFF`.
 *
 * Sólo consideramos `STATE_ON` como "encendido" — los estados transitorios
 * cuentan como apagado para evitar que la UI parpadee mientras el sistema
 * está negociando.
 */
private class AndroidBluetoothReachability(
    private val context: Context,
) : BluetoothReachability {

    private val _isOn = MutableStateFlow(false)
    override val isOn: StateFlow<Boolean> = _isOn.asStateFlow()

    private val adapter: BluetoothAdapter? by lazy {
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action != BluetoothAdapter.ACTION_STATE_CHANGED) return
            val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
            _isOn.value = state == BluetoothAdapter.STATE_ON
        }
    }

    override fun start() {
        if (com.neomambi.meshchat.ScreenshotMode.enabled) { _isOn.value = true; return }
        // Snapshot inicial
        _isOn.value = adapter?.isEnabled == true
        runCatching {
            context.registerReceiver(receiver, IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED))
        }
    }

    override fun stop() {
        runCatching { context.unregisterReceiver(receiver) }
        _isOn.value = false
    }
}

actual class BluetoothReachabilityFactory {
    actual fun create(): BluetoothReachability =
        AndroidBluetoothReachability(AndroidContextHolder.context)
}
