// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.neomambi.meshchat.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBCentralManagerDelegateProtocol
import platform.CoreBluetooth.CBManagerStatePoweredOn
import platform.darwin.NSObject

/**
 * iOS expone el power-state del adaptador BT vía `CBCentralManager.state`.
 * Creamos un manager dedicado sólo para observar el state — no escanea ni
 * conecta, así que no compite con [com.neomambi.freedom.mesh.ble.IosBleCentralDriver].
 *
 * El CBManager se inicializa con un delegate y `state` cambia de
 * `CBManagerStateUnknown` a `CBManagerStatePoweredOn`/`PoweredOff` en cuanto
 * el sistema responde, así que la primera lectura tras `init` es válida.
 *
 * Aviso: instanciar `CBCentralManager` puede disparar el prompt de permiso
 * de Bluetooth si el `NSBluetoothAlwaysUsageDescription` está en el plist
 * y la app aún no lo concedió. Es el comportamiento esperado.
 */
private class IosBluetoothReachability : BluetoothReachability {

    private val _isOn = MutableStateFlow(false)
    override val isOn: StateFlow<Boolean> = _isOn.asStateFlow()

    private var manager: CBCentralManager? = null
    private val delegate = object : NSObject(), CBCentralManagerDelegateProtocol {
        override fun centralManagerDidUpdateState(central: CBCentralManager) {
            _isOn.value = central.state == CBManagerStatePoweredOn
        }
    }

    override fun start() {
        if (com.neomambi.meshchat.ScreenshotMode.enabled) { _isOn.value = true; return }
        if (manager != null) return
        manager = CBCentralManager(delegate, null)
    }

    override fun stop() {
        manager = null
        _isOn.value = false
    }
}

actual class BluetoothReachabilityFactory {
    actual fun create(): BluetoothReachability = IosBluetoothReachability()
}
