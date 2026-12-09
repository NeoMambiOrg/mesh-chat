// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private class AndroidBackgroundLifecycle : BackgroundLifecycle, DefaultLifecycleObserver {

    private val _state = MutableStateFlow(AppLifecycleState.FOREGROUND)
    override val state: StateFlow<AppLifecycleState> = _state.asStateFlow()

    init {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        _state.value = AppLifecycleState.FOREGROUND
    }

    override fun onStop(owner: LifecycleOwner) {
        _state.value = AppLifecycleState.BACKGROUND
    }
}

actual class BackgroundLifecycleFactory {
    actual fun create(): BackgroundLifecycle = AndroidBackgroundLifecycle()
}
