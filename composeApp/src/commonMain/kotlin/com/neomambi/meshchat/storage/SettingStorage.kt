// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.storage

import com.russhwolf.settings.Settings
import kotlinx.serialization.json.Json

object SettingStorage {

    val settings: Settings = Settings()
    val json = Json { ignoreUnknownKeys = true }

    inline fun <reified T> saveData(key: com.neomambi.meshchat.storage.SettingKey, data: T) {
        settings.putString(key.name, json.encodeToString(data))
    }

    inline fun <reified T> getData(key: com.neomambi.meshchat.storage.SettingKey): T? {
        try {
            val data = settings.getString(key.name, "")
            return json.decodeFromString<T>(data)
        } catch (_: Exception) {
            return null
        }
    }

    fun saveBoolean(key: com.neomambi.meshchat.storage.SettingKey, value: Boolean) {
        settings.putBoolean(key.name, value)
    }

    fun getBoolean(key: com.neomambi.meshchat.storage.SettingKey, defaultValue: Boolean = false): Boolean {
        return settings.getBoolean(key.name, defaultValue)
    }

    fun saveString(key: com.neomambi.meshchat.storage.SettingKey, value: String) {
        settings.putString(key.name, value)
    }

    fun getString(key: com.neomambi.meshchat.storage.SettingKey, defaultValue: String = ""): String {
        return settings.getString(key.name, defaultValue)
    }

    fun removeData(key: com.neomambi.meshchat.storage.SettingKey) {
        settings.remove(key.name)
    }

    fun saveInt(key: com.neomambi.meshchat.storage.SettingKey, value: Int) {
        settings.putInt(key.name, value)
    }

    fun getInt(key: com.neomambi.meshchat.storage.SettingKey, defaultValue: Int = 0): Int {
        return settings.getInt(key.name, defaultValue)
    }

    fun clearAll() {
        settings.clear()
    }
}

enum class SettingKey {
    USER,
    AUTH_TOKEN,
    SESSION,
    IS_PREMIUM_USER,
    USER_PREMIUM_PLAN,
    THEME_MODE,
    RELAY_ENABLED,
    CONTACT_KEYS,
    ONBOARDING_DISMISSED,
    SHOW_ADVANCED_INFO,

    /**
     * Marca de que ya se ejecutó la re-indexación de PeerIDs al pasar de la
     * derivación sobre clave privada a la canónica sobre clave pública.
     * Ver [com.neomambi.meshchat.data.IdentityMigration].
     */
    PEER_ID_DERIVATION_MIGRATED,
}