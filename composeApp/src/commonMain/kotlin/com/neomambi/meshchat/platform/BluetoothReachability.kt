// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import kotlinx.coroutines.flow.StateFlow

/**
 * Estado reactivo del adaptador Bluetooth del dispositivo.
 *
 * `true` cuando el OS reporta el adaptador encendido y disponible para
 * scan/advertise. Si el usuario apaga el BT desde el menú del sistema,
 * o el OS lo desactiva por modo avión, este flow baja a `false`.
 *
 * NO indica permiso concedido — los permisos los gestiona
 * [PermissionsController]. Sólo el power-state del adaptador.
 */
interface BluetoothReachability {
    val isOn: StateFlow<Boolean>
    fun start()
    fun stop()
}

expect class BluetoothReachabilityFactory() {
    fun create(): BluetoothReachability
}
