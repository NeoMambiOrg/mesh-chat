// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.neomambi.meshchat.AppContainer
import com.neomambi.meshchat.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Servicio en primer plano que mantiene la mesh BLE viva mientras la app está en
 * background. Arranca el [MeshService] del [AppContainer] y los drivers BLE.
 */
class MeshForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var startedJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel(this)
        val notification = buildNotification(this)
        // Android 14+ aborta startForeground() si el foregroundServiceType incluye
        // CONNECTED_DEVICE pero el runtime grant de BLUETOOTH_CONNECT/SCAN/ADVERTISE
        // no está concedido. Calculamos el flag a partir de los permisos efectivos
        // y omitimos CONNECTED_DEVICE si no hay un grant válido — DATA_SYNC sigue
        // siendo válido y permite que el servicio arranque incluso sin BT.
        val fgsType = computeForegroundServiceType()
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
        } catch (e: Throwable) {
            android.util.Log.e(
                LOG_TAG,
                "startForeground denied (fgsType=$fgsType) — stopping service",
                e,
            )
            stopSelf()
            return START_NOT_STICKY
        }
        startMeshIfNeeded()
        return START_STICKY
    }

    /**
     * En Android < 14 el sistema no exige tipo en la llamada — pasamos 0.
     * En 14+ filtramos los tipos según los runtime grants. `connectedDevice`
     * exige BLUETOOTH_CONNECT/SCAN/ADVERTISE; si ninguno está concedido, sólo
     * declaramos `dataSync`.
     */
    private fun computeForegroundServiceType(): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return 0
        var type = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        if (hasAnyBluetoothPermission()) {
            type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
        }
        return type
    }

    private fun hasAnyBluetoothPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return isGranted(Manifest.permission.BLUETOOTH_CONNECT) ||
            isGranted(Manifest.permission.BLUETOOTH_SCAN) ||
            isGranted(Manifest.permission.BLUETOOTH_ADVERTISE)
    }

    private fun isGranted(perm: String): Boolean =
        ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED

    override fun onDestroy() {
        super.onDestroy()
        runCatching { stopMesh() }
        serviceScope.cancel()
    }

    private fun startMeshIfNeeded() {
        if (startedJob != null) return
        startedJob = serviceScope.launch {
            val container = AppContainer.current
            container.bleTransport.start()
            container.meshService.start()
            // Tras un breve momento, announce inicial (drivers ya escuchan).
            container.meshService.announceSelf()
        }
    }

    private fun stopMesh() {
        val container = AppContainer.current
        // meshService.stop() es ahora suspend (manda LEAVE broadcast antes de
        // tirar loops), así que va dentro del scope. El orden importa: primero
        // LEAVE/stop del mesh layer, después del transport — si tiramos el
        // BLE primero, el LEAVE no llega a salir por el wire.
        serviceScope.launch {
            container.meshService.stop()
            container.bleTransport.stop()
        }
        startedJob?.cancel()
        startedJob = null
    }

    private fun buildNotification(ctx: Context): Notification =
        NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setContentTitle(ctx.getString(R.string.mesh_notification_title))
            .setContentText(ctx.getString(R.string.mesh_notification_text))
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    companion object {
        private const val CHANNEL_ID = "neomambi_mesh"
        private const val NOTIFICATION_ID = 1001
        private const val LOG_TAG = "MeshForegroundService"

        private fun ensureChannel(ctx: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = ctx.getSystemService(NotificationManager::class.java)
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "Mesh activa",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "Mantiene la red mesh Bluetooth viva en segundo plano"
                        setShowBadge(false)
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        }
    }
}
