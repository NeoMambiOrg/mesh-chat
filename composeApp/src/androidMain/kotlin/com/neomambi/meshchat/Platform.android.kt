// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import android.os.Build

class AndroidPlatform : com.neomambi.meshchat.Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): com.neomambi.meshchat.Platform = AndroidPlatform()