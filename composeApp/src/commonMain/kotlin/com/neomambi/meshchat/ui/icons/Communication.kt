// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

// Geometry adapted from Lucide (ISC) and Feather (MIT); see LICENSE.txt in this package.

private var _mail: ImageVector? = null
val NmIcons.Mail: ImageVector
    get() = _mail ?: nmIcon("Mail",
        "M3 5 H21 V19 H3 Z M3 5 L12 12 21 5"
    ).also { _mail = it }

private var _mailRead: ImageVector? = null
val NmIcons.MailRead: ImageVector
    get() = _mailRead ?: nmIcon("MailRead",
        "M3 5 H21 V13 M3 5 L12 12 21 5 M3 5 V19 H12 M15 18 L18 21 22 16"
    ).also { _mailRead = it }

private var _message: ImageVector? = null
val NmIcons.Message: ImageVector
    get() = _message ?: nmIcon("Message",
        "M21 4 V16 Q21 18 19 18 H8 L3 22 V4 Q3 2 5 2 H19 Q21 2 21 4 Z M7 7 H17 M7 12 H14"
    ).also { _message = it }

private var _chat: ImageVector? = null
val NmIcons.Chat: ImageVector
    get() = _chat ?: nmIcon("Chat",
        "M21 11 A9 9 0 0 1 9 19.5 L3 21 4.5 15 A9 9 0 1 1 21 11 Z"
    ).also { _chat = it }

private var _forum: ImageVector? = null
val NmIcons.Forum: ImageVector
    get() = _forum ?: nmIcon("Forum",
        "M4 3 H17 V14 H8 L3 18 V4 Q3 3 4 3 Z M17 7 H21 V22 L16 18 H10 V14"
    ).also { _forum = it }

private var _send: ImageVector? = null
val NmIcons.Send: ImageVector
    get() = _send ?: nmIcon("Send",
        "M22 2 L15 22 11 13 2 9 Z M11 13 L22 2", autoMirror = true
    ).also { _send = it }

private var _phone: ImageVector? = null
val NmIcons.Phone: ImageVector
    get() = _phone ?: nmIcon("Phone",
        "M5 3 H9 L11 8 8 10 Q10 14 14 16 L16 13 21 15 V19 Q21 21 19 21 Q5 20 3 6 Q3 3 5 3 Z"
    ).also { _phone = it }

private var _smartphone: ImageVector? = null
val NmIcons.Smartphone: ImageVector
    get() = _smartphone ?: nmIcon("Smartphone",
        "M7 2 H17 Q19 2 19 4 V20 Q19 22 17 22 H7 Q5 22 5 20 V4 Q5 2 7 2 Z M10 18 H14"
    ).also { _smartphone = it }

private var _bell: ImageVector? = null
val NmIcons.Bell: ImageVector
    get() = _bell ?: nmIcon("Bell",
        "M18 8 A6 6 0 0 0 6 8 Q6 14 3 17 H21 Q18 14 18 8 Z M10 21 H14"
    ).also { _bell = it }

private var _bellRing: ImageVector? = null
val NmIcons.BellRing: ImageVector
    get() = _bellRing ?: nmIcon("BellRing",
        "M18 8 A6 6 0 0 0 6 8 Q6 14 3 17 H21 Q18 14 18 8 Z M10 21 H14 M3 3 L2 7 M21 3 L22 7"
    ).also { _bellRing = it }

private var _megaphone: ImageVector? = null
val NmIcons.Megaphone: ImageVector
    get() = _megaphone ?: nmIcon("Megaphone",
        "M3 10 H7 L20 4 V20 L7 14 H3 Z M7 14 L9 21 H13 L11 16"
    ).also { _megaphone = it }

private var _contact: ImageVector? = null
val NmIcons.Contact: ImageVector
    get() = _contact ?: nmIcon("Contact",
        "M16 2v2 M8 2v2 M7 22v-2a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v2 M15 11a3 3 0 1 1-6 0a3 3 0 1 1 6 0 M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z"
    ).also { _contact = it }

private var _headphones: ImageVector? = null
val NmIcons.Headphones: ImageVector
    get() = _headphones ?: nmIcon("Headphones",
        "M3 14h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a9 9 0 0 1 18 0v7a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3"
    ).also { _headphones = it }

private var _support: ImageVector? = null
val NmIcons.Support: ImageVector
    get() = _support ?: nmIcon("Support",
        "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 M16 12 a4 4 0 1 1 -8 0 a4 4 0 1 1 8 0 M5 5 L9 9 M15 15 L19 19 M5 19 L9 15 M15 9 L19 5"
    ).also { _support = it }
