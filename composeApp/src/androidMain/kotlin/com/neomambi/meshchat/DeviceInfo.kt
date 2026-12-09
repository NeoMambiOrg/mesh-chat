// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import android.os.Build
import android.content.Context
import android.annotation.SuppressLint
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import java.util.*
import androidx.core.content.edit

actual object DeviceInfo {
    private lateinit var applicationContext: Context

    fun init(context: Context) {
        applicationContext = context.applicationContext
    }

    actual fun getAppVersion(): String {
        return BuildConfig.VERSION_NAME
    }

    actual fun getBuildNumber(): String {
        return BuildConfig.VERSION_CODE.toString()
    }

    actual fun getPackageName(): String {
        return applicationContext.packageName
    }

    actual fun getPlatform(): String {
        return "android"
    }

    actual fun isiOS(): Boolean {
        return false
    }

    actual fun isAndroid(): Boolean {
        return true
    }

    actual fun getDeviceModel(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}"
    }

    actual fun getDeviceManufacturer(): String {
        return Build.MANUFACTURER
    }

    actual fun getOSVersion(): String {
        return Build.VERSION.RELEASE
    }

    actual fun getDeviceLanguage(): String {
        return Locale.getDefault().language
    }

    actual fun getDeviceRegion(): String {
        return Locale.getDefault().country
    }

    actual fun getTimeZone(): String {
        return TimeZone.getDefault().id
    }

    actual fun isDeviceRooted(): Boolean {
        return try {
            Runtime.getRuntime().exec("su").waitFor() == 0
        } catch (_: Exception) {
            false
        }
    }

    @SuppressLint("HardwareIds")
    actual fun getDeviceId(): String {
        // Usar un identificador único persistente seguro
        // Considerar implementar un UUID persistente almacenado de forma segura
        return Settings.Secure.getString(applicationContext.contentResolver, Settings.Secure.ANDROID_ID)
    }

    actual fun getInstallId(): String {
        // Implementar generación y almacenamiento de UUID para la instalación
        val sharedPrefs = applicationContext.getSharedPreferences("device_info", Context.MODE_PRIVATE)
        var installId = sharedPrefs.getString("install_id", null)
        if (installId == null) {
            installId = UUID.randomUUID().toString()
            sharedPrefs.edit { putString("install_id", installId) }
        }
        return installId
    }

    actual fun hasNotificationsEnabled(): Boolean {
        return NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()
    }

    fun getContext(): Context {
        return applicationContext
    }
}