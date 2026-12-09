// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

expect object DeviceInfo {
    // Información básica de la app
    fun getAppVersion(): String
    fun getBuildNumber(): String
    fun getPackageName(): String

    // Información del dispositivo
    fun getPlatform(): String
    fun isiOS(): Boolean
    fun isAndroid(): Boolean
    fun getDeviceModel(): String
    fun getDeviceManufacturer(): String
    fun getOSVersion(): String

    // Información de idioma y región
    fun getDeviceLanguage(): String
    fun getDeviceRegion(): String
    fun getTimeZone(): String

    // Información de seguridad
    fun isDeviceRooted(): Boolean  // root en Android o jailbreak en iOS

    // Identificadores únicos
    fun getDeviceId(): String     // ID único persistente del dispositivo
    fun getInstallId(): String    // ID único para esta instalación de la app

    // Estado de permisos críticos
    fun hasNotificationsEnabled(): Boolean
}