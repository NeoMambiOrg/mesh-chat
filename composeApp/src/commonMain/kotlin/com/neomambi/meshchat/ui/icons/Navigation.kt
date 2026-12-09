// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

// Geometry adapted from Lucide (ISC) and Feather (MIT); see LICENSE.txt in this package.

private var _back: ImageVector? = null
val NmIcons.Back: ImageVector
    get() = _back ?: nmIcon("Back",
        "M19 12 H5 M12 19 L5 12 12 5", autoMirror = true
    ).also { _back = it }

private var _forward: ImageVector? = null
val NmIcons.Forward: ImageVector
    get() = _forward ?: nmIcon("Forward",
        "M5 12 H19 M12 5 L19 12 12 19", autoMirror = true
    ).also { _forward = it }

private var _up: ImageVector? = null
val NmIcons.Up: ImageVector
    get() = _up ?: nmIcon("Up",
        "M12 19 V5 M5 12 L12 5 19 12"
    ).also { _up = it }

private var _chevronLeft: ImageVector? = null
val NmIcons.ChevronLeft: ImageVector
    get() = _chevronLeft ?: nmIcon("ChevronLeft",
        "M15 18 L9 12 15 6", autoMirror = true
    ).also { _chevronLeft = it }

private var _chevronRight: ImageVector? = null
val NmIcons.ChevronRight: ImageVector
    get() = _chevronRight ?: nmIcon("ChevronRight",
        "M9 18 L15 12 9 6", autoMirror = true
    ).also { _chevronRight = it }

private var _chevronDown: ImageVector? = null
val NmIcons.ChevronDown: ImageVector
    get() = _chevronDown ?: nmIcon("ChevronDown",
        "M6 9 L12 15 18 9"
    ).also { _chevronDown = it }

private var _chevronUp: ImageVector? = null
val NmIcons.ChevronUp: ImageVector
    get() = _chevronUp ?: nmIcon("ChevronUp",
        "M6 15 L12 9 18 15"
    ).also { _chevronUp = it }

private var _home: ImageVector? = null
val NmIcons.Home: ImageVector
    get() = _home ?: nmIcon("Home",
        "M3 10 L12 3 21 10 V20 Q21 21 20 21 H15 V14 H9 V21 H4 Q3 21 3 20 Z"
    ).also { _home = it }

private var _externalLink: ImageVector? = null
val NmIcons.ExternalLink: ImageVector
    get() = _externalLink ?: nmIcon("ExternalLink",
        "M15 3 H21 V9 M10 14 L21 3 M10 3 H5 Q3 3 3 5 V19 Q3 21 5 21 H19 Q21 21 21 19 V14", autoMirror = true
    ).also { _externalLink = it }

private var _logout: ImageVector? = null
val NmIcons.Logout: ImageVector
    get() = _logout ?: nmIcon("Logout",
        "M9 21 H5 Q3 21 3 19 V5 Q3 3 5 3 H9 M16 17 L21 12 16 7 M21 12 H9", autoMirror = true
    ).also { _logout = it }

private var _reply: ImageVector? = null
val NmIcons.Reply: ImageVector
    get() = _reply ?: nmIcon("Reply",
        "M9 10 L4 6 9 2 M4 6 H14 Q20 6 20 12 V20", autoMirror = true
    ).also { _reply = it }

private var _more: ImageVector? = null
val NmIcons.More: ImageVector
    get() = _more ?: nmIcon("More",
        "M5.5 12 a0.5 0.5 0 1 1 -1.0 0 a0.5 0.5 0 1 1 1.0 0 M12.5 12 a0.5 0.5 0 1 1 -1.0 0 a0.5 0.5 0 1 1 1.0 0 M19.5 12 a0.5 0.5 0 1 1 -1.0 0 a0.5 0.5 0 1 1 1.0 0"
    ).also { _more = it }
