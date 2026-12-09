// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import platform.Foundation.*
import platform.UIKit.*
import platform.Foundation.NSUUID.Companion.UUID
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNUserNotificationCenter

actual object DeviceInfo {
    actual fun getAppVersion(): String {
        return NSBundle.mainBundle.infoDictionary?.get("CFBundleShortVersionString") as? String ?: "Unknown"
    }

    actual fun getBuildNumber(): String {
        return NSBundle.mainBundle.infoDictionary?.get("CFBundleVersion") as? String ?: "Unknown"
    }

    actual fun getPackageName(): String {
        return NSBundle.mainBundle.bundleIdentifier ?: "Unknown"
    }

    actual fun getPlatform(): String {
        return "ios"
    }

    actual fun isiOS(): Boolean {
        return true
    }

    actual fun isAndroid(): Boolean {
        return false
    }

    actual fun getDeviceModel(): String {
        return UIDevice.currentDevice.model
    }

    actual fun getDeviceManufacturer(): String {
        return "Apple"
    }

    actual fun getOSVersion(): String {
        return UIDevice.currentDevice.systemVersion
    }

    actual fun getDeviceLanguage(): String {
        return NSLocale.currentLocale.languageCode
    }

    actual fun getDeviceRegion(): String {
        return NSLocale.currentLocale.countryCode ?: "Unknown"
    }

    actual fun getTimeZone(): String {
        return NSTimeZone.localTimeZone.name
    }

    actual fun isDeviceRooted(): Boolean {
        val paths = listOf(
            "/Applications/Cydia.app",
            "/Library/MobileSubstrate/MobileSubstrate.dylib",
            "/bin/bash",
            "/usr/sbin/sshd",
            "/etc/apt",
            "/private/var/lib/apt/"
        )
        return paths.any { NSFileManager.defaultManager.fileExistsAtPath(it) }
    }

    actual fun getDeviceId(): String {
        return UIDevice.currentDevice.identifierForVendor?.UUIDString ?: UUID().UUIDString
    }

    actual fun getInstallId(): String {
        val defaults = NSUserDefaults.standardUserDefaults
        var installId = defaults.stringForKey("install_id")
        if (installId == null) {
            installId = UUID().UUIDString
            defaults.setObject(installId, "install_id")
            defaults.synchronize()
        }
        return installId
    }

    actual fun hasNotificationsEnabled(): Boolean {
        val notificationCenter = UNUserNotificationCenter.currentNotificationCenter()
        var isEnabled = false
        notificationCenter.getNotificationSettingsWithCompletionHandler { settings ->
            isEnabled = settings?.authorizationStatus == UNAuthorizationStatusAuthorized
        }
        return isEnabled
    }
}