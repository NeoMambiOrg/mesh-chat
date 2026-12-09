// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import android.app.Application
import android.content.Context

/**
 * Punto único de acceso al [Context] de Application desde código KMP.
 * Se inyecta una sola vez desde [com.neomambi.meshchat.AndroidApp].
 */
object AndroidContextHolder {
    @Volatile
    private var appContext: Context? = null

    fun install(application: Application) {
        appContext = application.applicationContext
    }

    val context: Context
        get() = appContext ?: error(
            "AndroidContextHolder not installed. Call AndroidContextHolder.install(this) from your Application.onCreate()."
        )
}
