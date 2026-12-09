// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

// Geometry adapted from Lucide (ISC) and Feather (MIT); see LICENSE.txt in this package.

private var _account: ImageVector? = null
val NmIcons.Account: ImageVector
    get() = _account ?: nmIcon("Account",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 M15 9 a3 3 0 1 1 -6 0 a3 3 0 1 1 6 0 M5 19 Q6 14 12 14 Q18 14 19 19"
    ).also { _account = it }

private var _person: ImageVector? = null
val NmIcons.Person: ImageVector
    get() = _person ?: nmIcon("Person",
        "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2 M16 7a4 4 0 1 1-8 0a4 4 0 1 1 8 0"
    ).also { _person = it }

private var _people: ImageVector? = null
val NmIcons.People: ImageVector
    get() = _people ?: nmIcon("People",
        "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M13 7a4 4 0 1 1-8 0a4 4 0 1 1 8 0 M22 21v-2a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75"
    ).also { _people = it }

private var _ai: ImageVector? = null
val NmIcons.Ai: ImageVector
    get() = _ai ?: nmIcon("Ai",
        "M12 3 V6 M10 3 H14 M5 6 H19 Q21 6 21 8 V19 Q21 21 19 21 H5 Q3 21 3 19 V8 Q3 6 5 6 Z M7 11 V13 M17 11 V13 M9 17 H15 M1.5 11 V16 M22.5 11 V16"
    ).also { _ai = it }

private var _sparkles: ImageVector? = null
val NmIcons.Sparkles: ImageVector
    get() = _sparkles ?: nmIcon("Sparkles",
        "M12 3 L14.5 9.5 21 12 14.5 14.5 12 21 9.5 14.5 3 12 9.5 9.5 Z M20 2 V6 M18 4 H22"
    ).also { _sparkles = it }

private var _miCuba: ImageVector? = null
val NmIcons.MiCuba: ImageVector
    get() = _miCuba ?: nmIcon("MiCuba",
        "M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z M4 22v-7"
    ).also { _miCuba = it }

private var _migration: ImageVector? = null
val NmIcons.Migration: ImageVector
    get() = _migration ?: nmIcon("Migration",
        "M17.8 19.2 16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z"
    ).also { _migration = it }

private var _services: ImageVector? = null
val NmIcons.Services: ImageVector
    get() = _services ?: nmIcon("Services",
        "M14 3 A6 6 0 0 0 7 11 L3 17 A3 3 0 0 0 7 21 L13 15 A6 6 0 0 0 21 8 L17 12 12 7 Z"
    ).also { _services = it }

private var _enterprise: ImageVector? = null
val NmIcons.Enterprise: ImageVector
    get() = _enterprise ?: nmIcon("Enterprise",
        "M4 21 V3 H16 V21 M16 9 H21 V21 M2 21 H22 M8 7 H12 M8 11 H12 M8 15 H12 M8 21 V19 H12 V21"
    ).also { _enterprise = it }

private var _store: ImageVector? = null
val NmIcons.Store: ImageVector
    get() = _store ?: nmIcon("Store",
        "M3 10 L5 3 H19 L21 10 M3 10 Q3 14 7.5 12 Q12 15 16.5 12 Q21 14 21 10 M4 13 V21 H20 V13 M9 21 V16 H15 V21"
    ).also { _store = it }

private var _globe: ImageVector? = null
val NmIcons.Globe: ImageVector
    get() = _globe ?: nmIcon("Globe",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 M2 12 H22 M12 2 Q4 12 12 22 Q20 12 12 2"
    ).also { _globe = it }

private var _location: ImageVector? = null
val NmIcons.Location: ImageVector
    get() = _location ?: nmIcon("Location",
        "M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0 M15 10a3 3 0 1 1-6 0a3 3 0 1 1 6 0"
    ).also { _location = it }

private var _school: ImageVector? = null
val NmIcons.School: ImageVector
    get() = _school ?: nmIcon("School",
        "M2 9 L12 4 22 9 12 14 Z M6 11 V17 Q12 22 18 17 V11 M22 9 V17"
    ).also { _school = it }

private var _restaurant: ImageVector? = null
val NmIcons.Restaurant: ImageVector
    get() = _restaurant ?: nmIcon("Restaurant",
        "M4 3 V9 Q4 11 7 11 Q10 11 10 9 V3 M7 3 V21 M20 21 V3 Q14 7 15 13 H20"
    ).also { _restaurant = it }

private var _gavel: ImageVector? = null
val NmIcons.Gavel: ImageVector
    get() = _gavel ?: nmIcon("Gavel",
        "M14 3 L21 10 17 14 10 7 Z M12 12 L3 21 M8 5 L12 1 M19 12 L23 8 M14 21 H22"
    ).also { _gavel = it }

private var _vote: ImageVector? = null
val NmIcons.Vote: ImageVector
    get() = _vote ?: nmIcon("Vote",
        "M9 3 L16 6 12 14 5 11 Z M4 12 L2 17 V21 H22 V17 L19 12 M2 17 H22 M10 17 H14"
    ).also { _vote = it }

private var _badge: ImageVector? = null
val NmIcons.Badge: ImageVector
    get() = _badge ?: nmIcon("Badge",
        "M17 8 a5 5 0 1 1 -10 0 a5 5 0 1 1 10 0 M8 12 L6 22 12 18 18 22 16 12"
    ).also { _badge = it }

private var _idCard: ImageVector? = null
val NmIcons.IdCard: ImageVector
    get() = _idCard ?: nmIcon("IdCard",
        "M3 4 H21 V20 H3 Z M10 10 a2 2 0 1 1 -4 0 a2 2 0 1 1 4 0 M5 16 Q8 12 11 16 M15 9 H18 M15 14 H18"
    ).also { _idCard = it }

private var _assignmentWarning: ImageVector? = null
val NmIcons.AssignmentWarning: ImageVector
    get() = _assignmentWarning ?: nmIcon("AssignmentWarning",
        "M9 3 H15 V6 H9 Z M9 4 H5 V21 H19 V4 H15 M12 10 V14 M12 18 H12.01"
    ).also { _assignmentWarning = it }

private var _ticket: ImageVector? = null
val NmIcons.Ticket: ImageVector
    get() = _ticket ?: nmIcon("Ticket",
        "M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z M13 5v2 M13 17v2 M13 11v2"
    ).also { _ticket = it }

private var _heartPulse: ImageVector? = null
val NmIcons.HeartPulse: ImageVector
    get() = _heartPulse ?: nmIcon("HeartPulse",
        "M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z M3.22 12H9.5l.5-1 2 4.5 2-7 1.5 3.5h5.27"
    ).also { _heartPulse = it }
