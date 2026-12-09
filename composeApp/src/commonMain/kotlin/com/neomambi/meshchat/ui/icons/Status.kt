// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

// Geometry adapted from Lucide (ISC) and Feather (MIT); see LICENSE.txt in this package.

private var _info: ImageVector? = null
val NmIcons.Info: ImageVector
    get() = _info ?: nmIcon("Info",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 M12 11 V17 M12 7 H12.01"
    ).also { _info = it }

private var _error: ImageVector? = null
val NmIcons.Error: ImageVector
    get() = _error ?: nmIcon("Error",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 M12 7 V13 M12 17 H12.01"
    ).also { _error = it }

private var _warning: ImageVector? = null
val NmIcons.Warning: ImageVector
    get() = _warning ?: nmIcon("Warning",
        "M10.3 3.8 Q12 1 13.7 3.8 L22 18 Q23 21 20 21 H4 Q1 21 2 18 Z M12 9 V13 M12 17 H12.01"
    ).also { _warning = it }

private var _help: ImageVector? = null
val NmIcons.Help: ImageVector
    get() = _help ?: nmIcon("Help",
        "M22 12a10 10 0 1 1-20 0a10 10 0 1 1 20 0 M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3 M12 17h.01"
    ).also { _help = it }

private var _checkCircle: ImageVector? = null
val NmIcons.CheckCircle: ImageVector
    get() = _checkCircle ?: nmIcon("CheckCircle",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 M8 12 L11 15 17 9"
    ).also { _checkCircle = it }

private var _circle: ImageVector? = null
val NmIcons.Circle: ImageVector
    get() = _circle ?: nmIcon("Circle",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12"
    ).also { _circle = it }

private var _priority: ImageVector? = null
val NmIcons.Priority: ImageVector
    get() = _priority ?: nmIcon("Priority",
        "M12 3 V14 M12 19 V21"
    ).also { _priority = it }

private var _verified: ImageVector? = null
val NmIcons.Verified: ImageVector
    get() = _verified ?: nmIcon("Verified",
        "M12 2 L15 4 19 5 20 9 22 12 20 15 19 19 15 20 12 22 9 20 5 19 4 15 2 12 4 9 5 5 9 4 Z M8 12 L11 15 16 9"
    ).also { _verified = it }

private var _shield: ImageVector? = null
val NmIcons.Shield: ImageVector
    get() = _shield ?: nmIcon("Shield",
        "M12 3 L21 6 V11 Q21 18 12 22 Q3 18 3 11 V6 Z M12 8 V13 M12 17 H12.01"
    ).also { _shield = it }

private var _sad: ImageVector? = null
val NmIcons.Sad: ImageVector
    get() = _sad ?: nmIcon("Sad",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 M8 8 H8.01 M16 8 H16.01 M8 17 Q12 12 16 17"
    ).also { _sad = it }

private var _lock: ImageVector? = null
val NmIcons.Lock: ImageVector
    get() = _lock ?: nmIcon("Lock",
        "M5 11h14a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2z M7 11V7a5 5 0 0 1 10 0v4"
    ).also { _lock = it }

private var _key: ImageVector? = null
val NmIcons.Key: ImageVector
    get() = _key ?: nmIcon("Key",
        "M13 8 a5 5 0 1 1 -10 0 a5 5 0 1 1 10 0 M11.5 11.5 L21 21 M17 17 L20 14 M14 14 L17 11"
    ).also { _key = it }

private var _clock: ImageVector? = null
val NmIcons.Clock: ImageVector
    get() = _clock ?: nmIcon("Clock",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 M12 6 V12 L16 14"
    ).also { _clock = it }

private var _history: ImageVector? = null
val NmIcons.History: ImageVector
    get() = _history ?: nmIcon("History",
        "M3 11 A9 9 0 1 1 3 17 M3 4 V11 H10 M12 7 V12 L16 14"
    ).also { _history = it }

private var _sun: ImageVector? = null
val NmIcons.Sun: ImageVector
    get() = _sun ?: nmIcon("Sun",
        "M16 12 a4 4 0 1 1 -8 0 a4 4 0 1 1 8 0 M12 2 V4 M12 20 V22 M2 12 H4 M20 12 H22 M5 5 L6.5 6.5 M17.5 17.5 L19 19 M5 19 L6.5 17.5 M17.5 6.5 L19 5"
    ).also { _sun = it }

private var _moon: ImageVector? = null
val NmIcons.Moon: ImageVector
    get() = _moon ?: nmIcon("Moon",
        "M21 13 A9 9 0 1 1 11 3 A7 7 0 0 0 21 13"
    ).also { _moon = it }

private var _bolt: ImageVector? = null
val NmIcons.Bolt: ImageVector
    get() = _bolt ?: nmIcon("Bolt",
        "M13 2 L3 14 H11 L10 22 21 9 H13 Z"
    ).also { _bolt = it }

private var _flame: ImageVector? = null
val NmIcons.Flame: ImageVector
    get() = _flame ?: nmIcon("Flame",
        "M12 3 Q13 8 17 10 L18 7 Q22 12 20 17 A8 8 0 0 1 4 17 Q2 12 7 7 Q6 12 9 13 Q13 9 12 3 Z"
    ).also { _flame = it }
