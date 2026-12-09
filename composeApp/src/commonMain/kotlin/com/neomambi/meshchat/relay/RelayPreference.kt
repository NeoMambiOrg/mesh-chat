// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.relay

import com.neomambi.meshchat.storage.SettingKey
import com.neomambi.meshchat.storage.SettingStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Preferencia persistente del usuario para activar/desactivar el relay
 * por internet.
 *
 * Default: **false** — el modelo principal es BLE puro peer-to-peer. El
 * relay por internet queda como opt-in. Una vez que el usuario lo
 * activa, la preferencia se persiste y se respeta en próximos arranques.
 */
class RelayPreference {

    private val _enabled = MutableStateFlow(loadInitial())
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun set(enabled: Boolean) {
        _enabled.value = enabled
        SettingStorage.saveBoolean(SettingKey.RELAY_ENABLED, enabled)
    }

    private fun loadInitial(): Boolean =
        SettingStorage.getBoolean(SettingKey.RELAY_ENABLED, defaultValue = false)
}
