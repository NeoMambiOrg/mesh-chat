// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

@file:OptIn(ExperimentalForeignApi::class)

package com.neomambi.meshchat.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionRecordPermissionDenied
import platform.AVFAudio.AVAudioSessionRecordPermissionGranted
import platform.AVFAudio.AVAudioSessionRecordPermissionUndetermined
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBManagerAuthorizationAllowedAlways
import platform.CoreBluetooth.CBManagerAuthorizationDenied
import platform.CoreBluetooth.CBManagerAuthorizationNotDetermined
import platform.CoreBluetooth.CBManagerAuthorizationRestricted
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNNotificationSettings
import platform.UserNotifications.UNUserNotificationCenter

/**
 * Implementación iOS real de [PermissionsController].
 *
 *  - **Bluetooth**: el sistema solicita autorización la primera vez que se
 *    instancia un `CBCentralManager`/`CBPeripheralManager`. Como nuestros
 *    drivers BLE se crean al arrancar la app (en `AppContainer`), iOS ya ha
 *    mostrado el diálogo cuando llegamos aquí. Sólo consultamos el estado
 *    actual; no relanzamos ningún prompt.
 *  - **Cámara**: `AVCaptureDevice.requestAccessForMediaType(...)` muestra el
 *    diálogo nativo.
 *  - **Micrófono**: `AVAudioSession.requestRecordPermission(...)`.
 *  - **Notificaciones**: `UNUserNotificationCenter.requestAuthorization(...)`.
 *  - **Localización**: no se usa en mesh offline; reportamos GRANTED.
 */
private class IosPermissionsController : PermissionsController {

    private val _statuses = MutableStateFlow(buildSnapshot())
    override val statuses: StateFlow<Map<PermissionGroup, PermissionStatus>> = _statuses.asStateFlow()

    override fun statusOf(group: PermissionGroup): PermissionStatus =
        currentStatusOf(group)

    override suspend fun request(group: PermissionGroup): PermissionResult =
        requestAll(setOf(group))[group] ?: PermissionResult(PermissionStatus.DENIED)

    override suspend fun requestAll(groups: Set<PermissionGroup>): Map<PermissionGroup, PermissionResult> {
        if (com.neomambi.meshchat.ScreenshotMode.enabled) return groups.associateWith { PermissionResult(PermissionStatus.GRANTED) }
        val result = mutableMapOf<PermissionGroup, PermissionResult>()
        for (group in groups) {
            val status = when (group) {
                PermissionGroup.BLUETOOTH -> requestBluetooth()
                PermissionGroup.CAMERA -> requestCamera()
                PermissionGroup.MICROPHONE -> requestMicrophone()
                PermissionGroup.NOTIFICATIONS -> requestNotifications()
                PermissionGroup.LOCATION -> PermissionStatus.GRANTED
            }
            result[group] = PermissionResult(status)
        }
        _statuses.value = buildSnapshot()
        return result
    }

    override fun openSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    }

    // ---------------- internals ----------------

    private fun buildSnapshot(): Map<PermissionGroup, PermissionStatus> =
        PermissionGroup.entries.associateWith { currentStatusOf(it) }

    private fun currentStatusOf(group: PermissionGroup): PermissionStatus = when (group) {
        PermissionGroup.BLUETOOTH -> bluetoothStatus()
        PermissionGroup.CAMERA -> cameraStatus()
        PermissionGroup.MICROPHONE -> microphoneStatus()
        PermissionGroup.NOTIFICATIONS -> notificationsStatusSync()
        PermissionGroup.LOCATION -> PermissionStatus.GRANTED
    }

    // ---- Bluetooth ----

    /**
     * iOS no expone un `request*` específico para Bluetooth — el prompt aparece
     * cuando se crea el manager. Como los drivers BLE ya han sido instanciados
     * por [com.neomambi.meshchat.AppContainer], en el peor caso el usuario
     * está todavía viendo el diálogo. Reportamos el estado actual; si está
     * `notDetermined`, el llamante puede reintentar tras un instante.
     */
    private suspend fun requestBluetooth(): PermissionStatus = bluetoothStatus()

    private fun bluetoothStatus(): PermissionStatus = when (CBCentralManager.authorization) {
        CBManagerAuthorizationAllowedAlways -> PermissionStatus.GRANTED
        CBManagerAuthorizationDenied -> PermissionStatus.DENIED
        CBManagerAuthorizationRestricted -> PermissionStatus.RESTRICTED
        CBManagerAuthorizationNotDetermined -> PermissionStatus.NOT_DETERMINED
        else -> PermissionStatus.NOT_DETERMINED
    }

    // ---- Camera ----

    private suspend fun requestCamera(): PermissionStatus {
        val current = cameraStatus()
        if (current == PermissionStatus.GRANTED || current == PermissionStatus.DENIED) return current
        val deferred = CompletableDeferred<Boolean>()
        AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
            deferred.complete(granted)
        }
        val granted = deferred.await()
        return if (granted) PermissionStatus.GRANTED else PermissionStatus.DENIED
    }

    private fun cameraStatus(): PermissionStatus =
        when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
            AVAuthorizationStatusAuthorized -> PermissionStatus.GRANTED
            AVAuthorizationStatusDenied -> PermissionStatus.DENIED
            AVAuthorizationStatusRestricted -> PermissionStatus.RESTRICTED
            AVAuthorizationStatusNotDetermined -> PermissionStatus.NOT_DETERMINED
            else -> PermissionStatus.NOT_DETERMINED
        }

    // ---- Microphone ----

    private suspend fun requestMicrophone(): PermissionStatus {
        val current = microphoneStatus()
        if (current == PermissionStatus.GRANTED || current == PermissionStatus.DENIED) return current
        val deferred = CompletableDeferred<Boolean>()
        AVAudioSession.sharedInstance().requestRecordPermission { granted ->
            deferred.complete(granted)
        }
        val granted = deferred.await()
        return if (granted) PermissionStatus.GRANTED else PermissionStatus.DENIED
    }

    private fun microphoneStatus(): PermissionStatus =
        when (AVAudioSession.sharedInstance().recordPermission) {
            AVAudioSessionRecordPermissionGranted -> PermissionStatus.GRANTED
            AVAudioSessionRecordPermissionDenied -> PermissionStatus.DENIED
            AVAudioSessionRecordPermissionUndetermined -> PermissionStatus.NOT_DETERMINED
            else -> PermissionStatus.NOT_DETERMINED
        }

    // ---- Notifications ----

    private suspend fun requestNotifications(): PermissionStatus {
        val deferred = CompletableDeferred<Boolean>()
        val options = UNAuthorizationOptionAlert or UNAuthorizationOptionBadge or UNAuthorizationOptionSound
        UNUserNotificationCenter.currentNotificationCenter()
            .requestAuthorizationWithOptions(options) { granted, _ ->
                deferred.complete(granted)
            }
        val granted = deferred.await()
        return if (granted) PermissionStatus.GRANTED else PermissionStatus.DENIED
    }

    /**
     * Snapshot síncrono — iOS la consulta async, pero exponemos el último valor
     * conocido vía [_statuses]. `requestNotifications` lo refresca tras pedir.
     */
    private fun notificationsStatusSync(): PermissionStatus = PermissionStatus.NOT_DETERMINED
}

@Suppress("CAST_NEVER_SUCCEEDS")
private fun UNNotificationSettings.toStatus(): PermissionStatus = when (authorizationStatus) {
    UNAuthorizationStatusAuthorized,
    UNAuthorizationStatusProvisional,
    UNAuthorizationStatusEphemeral -> PermissionStatus.GRANTED
    UNAuthorizationStatusDenied -> PermissionStatus.DENIED
    UNAuthorizationStatusNotDetermined -> PermissionStatus.NOT_DETERMINED
    else -> PermissionStatus.NOT_DETERMINED
}

actual class PermissionsControllerFactory {
    actual fun create(): PermissionsController = IosPermissionsController()
}
