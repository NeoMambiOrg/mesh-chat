// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

// Iconos propios de IA Chat, con la misma rejilla y trazo que el resto de NmIcons.
// Geometry adapted from Lucide (ISC); see LICENSE.txt in this package.

private var _mic: ImageVector? = null
val NmIcons.Mic: ImageVector
    get() = _mic ?: nmIcon("Mic",
        "M15 5 V12 a3 3 0 0 1 -6 0 V5 a3 3 0 0 1 6 0 Z M19 10 V12 a7 7 0 0 1 -14 0 V10 M12 19 V22"
    ).also { _mic = it }

private var _volume: ImageVector? = null
val NmIcons.Volume: ImageVector
    get() = _volume ?: nmIcon("Volume",
        "M11 5 L6 9 H2 V15 H6 L11 19 Z M15.5 8.5 a5 5 0 0 1 0 7 M19 5 a10 10 0 0 1 0 14"
    ).also { _volume = it }

private var _download: ImageVector? = null
val NmIcons.Download: ImageVector
    get() = _download ?: nmIcon("Download",
        "M21 15 V19 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 V15 M7 10 L12 15 17 10 M12 15 V3"
    ).also { _download = it }

private var _menu: ImageVector? = null
val NmIcons.Menu: ImageVector
    get() = _menu ?: nmIcon("Menu",
        "M4 6 H20 M4 12 H20 M4 18 H14"
    ).also { _menu = it }

private var _cpu: ImageVector? = null
val NmIcons.Cpu: ImageVector
    get() = _cpu ?: nmIcon("Cpu",
        "M6 6 H18 V18 H6 Z M10 10 H14 V14 H10 Z M9 2 V6 M15 2 V6 M9 18 V22 M15 18 V22 M2 9 H6 M2 15 H6 M18 9 H22 M18 15 H22"
    ).also { _cpu = it }

private var _flag: ImageVector? = null
val NmIcons.Flag: ImageVector
    get() = _flag ?: nmIcon("Flag",
        "M4 15 C7 13 9 17 12 15 C15 13 17 17 20 15 V4 C17 6 15 2 12 4 C9 6 7 2 4 4 Z M4 22 V15"
    ).also { _flag = it }

private var _activity: ImageVector? = null
val NmIcons.Activity: ImageVector
    get() = _activity ?: nmIcon("Activity",
        "M22 12 H18 L15 21 9 3 6 12 H2"
    ).also { _activity = it }

private var _sidebar: ImageVector? = null
val NmIcons.Sidebar: ImageVector
    get() = _sidebar ?: nmIcon("Sidebar",
        "M5 3 H19 a2 2 0 0 1 2 2 V19 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 V5 a2 2 0 0 1 2 -2 Z M9 3 V21"
    ).also { _sidebar = it }

private var _attach: ImageVector? = null
val NmIcons.Attach: ImageVector
    get() = _attach ?: nmIcon("Attach",
        "M21.4 11 L12.3 20.2 a6 6 0 0 1 -8.5 -8.5 L12.4 3.1 a4 4 0 0 1 5.7 5.7 L9.4 17.4 a2 2 0 0 1 -2.8 -2.8 L15.1 6.1"
    ).also { _attach = it }

private var _compress: ImageVector? = null
val NmIcons.Compress: ImageVector
    get() = _compress ?: nmIcon("Compress",
        "M4 14 H10 V20 M20 10 H14 V4 M14 10 L21 3 M3 21 L10 14"
    ).also { _compress = it }

private var _brain: ImageVector? = null
val NmIcons.Brain: ImageVector
    get() = _brain ?: nmIcon("Brain",
        "M12 5 a3 3 0 1 0 -6 0.1 a4 4 0 0 0 -2.5 5.8 a4 4 0 0 0 0.5 6.6 A4 4 0 1 0 12 18 Z M12 5 a3 3 0 1 1 6 0.1 a4 4 0 0 1 2.5 5.8 a4 4 0 0 1 -0.5 6.6 A4 4 0 1 1 12 18 Z"
    ).also { _brain = it }
