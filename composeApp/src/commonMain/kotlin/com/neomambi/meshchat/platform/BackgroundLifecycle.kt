// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import kotlinx.coroutines.flow.StateFlow

enum class AppLifecycleState { FOREGROUND, BACKGROUND, INACTIVE }

interface BackgroundLifecycle {
    val state: StateFlow<AppLifecycleState>
}

expect class BackgroundLifecycleFactory() {
    fun create(): BackgroundLifecycle
}
