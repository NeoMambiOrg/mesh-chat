// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación real de [PermissionsController] para Android. Necesita
 * `attachActivity()` antes del primer `request*()` — se hace desde
 * `MainActivity.onCreate()`.
 */
class AndroidPermissionsController(private val appContext: Context) : PermissionsController {

    private var activity: ComponentActivity? = null
    private var launcher: ActivityResultLauncher<Array<String>>? = null
    private var pendingResult: CompletableDeferred<Map<String, Boolean>>? = null

    private val _statuses = MutableStateFlow(buildInitialStatuses(appContext))
    override val statuses: StateFlow<Map<PermissionGroup, PermissionStatus>> = _statuses.asStateFlow()

    fun attachActivity(componentActivity: ComponentActivity) {
        this.activity = componentActivity
        this.launcher = componentActivity.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            pendingResult?.complete(result)
            pendingResult = null
            // Refresca el snapshot tras un grant/deny.
            _statuses.value = buildInitialStatuses(appContext)
        }
    }

    fun detachActivity() {
        activity = null
        launcher = null
    }

    override fun statusOf(group: PermissionGroup): PermissionStatus =
        _statuses.value[group] ?: PermissionStatus.NOT_DETERMINED

    override suspend fun request(group: PermissionGroup): PermissionResult =
        requestAll(setOf(group))[group] ?: PermissionResult(PermissionStatus.DENIED)

    override suspend fun requestAll(groups: Set<PermissionGroup>): Map<PermissionGroup, PermissionResult> {
        val launcher = launcher ?: error("PermissionsController not attached to an activity")
        val perms = groups.flatMap { permissionsFor(it) }.toSet().toTypedArray()
        if (perms.isEmpty()) return groups.associateWith { PermissionResult(PermissionStatus.GRANTED) }

        val deferred = CompletableDeferred<Map<String, Boolean>>()
        pendingResult = deferred
        launcher.launch(perms)
        val result = deferred.await()

        return groups.associateWith { group ->
            val granted = permissionsFor(group).all { result[it] == true || isGranted(it) }
            val rationale = activity?.let { a -> permissionsFor(group).any { shouldShowRationale(a, it) } } ?: false
            PermissionResult(
                status = if (granted) PermissionStatus.GRANTED else PermissionStatus.DENIED,
                rationaleNeeded = rationale,
            )
        }
    }

    override fun openSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", appContext.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        appContext.startActivity(intent)
    }

    // -------- internals --------

    private fun buildInitialStatuses(ctx: Context): Map<PermissionGroup, PermissionStatus> =
        PermissionGroup.entries.associateWith { group ->
            val perms = permissionsFor(group)
            if (perms.isEmpty()) PermissionStatus.GRANTED
            else if (perms.all { isGranted(it) }) PermissionStatus.GRANTED
            else PermissionStatus.NOT_DETERMINED
        }

    private fun isGranted(perm: String): Boolean =
        ContextCompat.checkSelfPermission(appContext, perm) == PackageManager.PERMISSION_GRANTED

    private fun shouldShowRationale(a: Activity, perm: String): Boolean =
        ActivityCompat.shouldShowRequestPermissionRationale(a, perm)

    private fun permissionsFor(group: PermissionGroup): List<String> = when (group) {
        PermissionGroup.BLUETOOTH -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                listOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_ADVERTISE,
                )
            } else {
                // Pre-API 31 también requiere localización para escaneo BLE.
                listOf(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
        PermissionGroup.LOCATION ->
            listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        PermissionGroup.MICROPHONE ->
            listOf(Manifest.permission.RECORD_AUDIO)
        PermissionGroup.NOTIFICATIONS ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                listOf(Manifest.permission.POST_NOTIFICATIONS)
            else emptyList()
        PermissionGroup.CAMERA ->
            listOf(Manifest.permission.CAMERA)
    }
}

actual class PermissionsControllerFactory {
    actual fun create(): PermissionsController =
        AndroidPermissionsController(AndroidContextHolder.context)
}
