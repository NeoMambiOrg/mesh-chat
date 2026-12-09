// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

// Iconos propios de Mesh Chat, en la misma rejilla de 24 y trazo redondo de 2.
// Geometry adapted from Lucide (ISC) and Feather (MIT); see LICENSE.txt in this package.

private var _bluetooth: ImageVector? = null
val NmIcons.Bluetooth: ImageVector
    get() = _bluetooth ?: nmIcon("Bluetooth",
        "M7 7 L17 17 12 22 V2 L17 7 7 17"
    ).also { _bluetooth = it }

private var _bluetoothOff: ImageVector? = null
val NmIcons.BluetoothOff: ImageVector
    get() = _bluetoothOff ?: nmIcon("BluetoothOff",
        "M17 17 L12 22 V12 M12 7 V2 L17 7 14.5 9.5 M7 7 L9.5 9.5 M7 17 L10 14 M2 2 L22 22"
    ).also { _bluetoothOff = it }

private var _wifi: ImageVector? = null
val NmIcons.Wifi: ImageVector
    get() = _wifi ?: nmIcon("Wifi",
        "M12 20 H12.01 M2 8.82 A15 15 0 0 1 22 8.82 M5 12.86 A10 10 0 0 1 19 12.86 M8.5 16.43 A5 5 0 0 1 15.5 16.43"
    ).also { _wifi = it }

private var _wifiOff: ImageVector? = null
val NmIcons.WifiOff: ImageVector
    get() = _wifiOff ?: nmIcon("WifiOff",
        "M12 20 H12.01 M8.5 16.43 A5 5 0 0 1 15.5 16.43 M5 12.86 A10 10 0 0 1 10.66 10.3 M2 8.82 A15 15 0 0 1 6.17 6.27 M10.66 5.08 A15 15 0 0 1 22 8.82 M16.85 11.25 A10 10 0 0 1 19 12.86 M2 2 L22 22"
    ).also { _wifiOff = it }

/** Gente cerca: un punto con ondas de radio a los lados (la mesh). */
private var _nearby: ImageVector? = null
val NmIcons.Nearby: ImageVector
    get() = _nearby ?: nmIcon("Nearby",
        "M12 10 A2 2 0 1 0 12 14 A2 2 0 1 0 12 10 M16.24 7.76 A6 6 0 0 1 16.24 16.24 M7.76 16.24 A6 6 0 0 1 7.76 7.76 M19.07 4.93 A10 10 0 0 1 19.07 19.07 M4.93 19.07 A10 10 0 0 1 4.93 4.93"
    ).also { _nearby = it }

private var _qrCode: ImageVector? = null
val NmIcons.QrCode: ImageVector
    get() = _qrCode ?: nmIcon("QrCode",
        "M3 3 H9 V9 H3 Z M15 3 H21 V9 H15 Z M3 15 H9 V21 H3 Z M15 15 H18 M21 15 V18 M18 21 H21 M15 18 V21 M18 18 H18.01"
    ).also { _qrCode = it }

/** Escanear: las cuatro esquinas del visor con una raya en medio. */
private var _scan: ImageVector? = null
val NmIcons.Scan: ImageVector
    get() = _scan ?: nmIcon("Scan",
        "M3 7 V5 Q3 3 5 3 H7 M17 3 H19 Q21 3 21 5 V7 M21 17 V19 Q21 21 19 21 H17 M7 21 H5 Q3 21 3 19 V17 M7 12 H17"
    ).also { _scan = it }

private var _cloud: ImageVector? = null
val NmIcons.Cloud: ImageVector
    get() = _cloud ?: nmIcon("Cloud",
        "M17.5 19 H9 A7 7 0 1 1 15.71 10 H17.5 A4.5 4.5 0 1 1 17.5 19 Z"
    ).also { _cloud = it }

private var _bug: ImageVector? = null
val NmIcons.Bug: ImageVector
    get() = _bug ?: nmIcon("Bug",
        "M8 9 Q8 5 12 5 Q16 5 16 9 V15 Q16 20 12 20 Q8 20 8 15 Z M12 20 V11 M8 13 H3 M21 13 H16 M4 8 L8 10 M20 8 L16 10 M4 19 L8 16.5 M20 19 L16 16.5 M9 3 L10.5 5 M15 3 L13.5 5"
    ).also { _bug = it }

private var _palette: ImageVector? = null
val NmIcons.Palette: ImageVector
    get() = _palette ?: nmIcon("Palette",
        "M12 2 A10 10 0 0 0 12 22 Q14 22 14 20 Q14 19 13.3 18.3 Q12.6 17.6 13.3 16.7 Q13.8 16 15 16 H17 A5 5 0 0 0 22 11 Q22 2 12 2 Z M7.5 10.5 H7.51 M10.5 7 H10.51 M15 7.5 H15.01"
    ).also { _palette = it }

private var _chart: ImageVector? = null
val NmIcons.Stats: ImageVector
    get() = _chart ?: nmIcon("Stats",
        "M4 20 V10 M10 20 V4 M16 20 V13 M22 20 H2"
    ).also { _chart = it }

private var _cloudOff: ImageVector? = null
val NmIcons.CloudOff: ImageVector
    get() = _cloudOff ?: nmIcon("CloudOff",
        "M9 7.2 A7 7 0 0 1 15.71 10 H17.5 A4.5 4.5 0 0 1 20.8 17.5 M17 19 H9 A7 7 0 0 1 5.1 6.1 M2 2 L22 22"
    ).also { _cloudOff = it }
