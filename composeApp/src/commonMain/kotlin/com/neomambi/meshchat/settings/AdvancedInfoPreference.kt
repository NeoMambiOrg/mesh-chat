// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.settings

import com.neomambi.meshchat.storage.SettingKey
import com.neomambi.meshchat.storage.SettingStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Preferencia "Mostrar información avanzada". Cuando está activa, cada burbuja
 * de chat expone un botón "Info" que abre un modal con metadatos del mensaje
 * útiles para debug de la red (status, timestamps, sesión Noise, transport).
 *
 * Default: false — la info avanzada sólo le sirve a quien debuggea la mesh.
 */
class AdvancedInfoPreference {

    private val _enabled = MutableStateFlow(loadInitial())
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun set(enabled: Boolean) {
        _enabled.value = enabled
        SettingStorage.saveBoolean(SettingKey.SHOW_ADVANCED_INFO, enabled)
    }

    private fun loadInitial(): Boolean =
        SettingStorage.getBoolean(SettingKey.SHOW_ADVANCED_INFO, defaultValue = false)
}
