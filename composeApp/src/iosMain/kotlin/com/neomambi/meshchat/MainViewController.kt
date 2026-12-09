// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import androidx.compose.ui.window.ComposeUIViewController
import com.neomambi.freedom.mesh.platform.Logger
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.setUnhandledExceptionHook

private var hookInstalled = false

@OptIn(ExperimentalNativeApi::class)
private fun installUnhandledExceptionHook() {
    if (hookInstalled) return
    hookInstalled = true
    // Sin este hook, cualquier excepción no atrapada en una corutina
    // de fondo (típicamente las que arranca FileKit para procesar el
    // PHPicker cuando una foto iCloud no se descarga porque no hay
    // internet) termina la app vía libc++abi: "terminating due to
    // uncaught exception". Aquí la logueamos en lugar de matar el
    // proceso. Android no necesita esto porque la JVM por defecto sólo
    // mata el thread que lanzó la excepción, no el proceso entero.
    setUnhandledExceptionHook { e ->
        Logger.error("UnhandledException", "uncaught: ${e.message}", e)
    }
}

private var platformInitDone = false

@OptIn(kotlin.experimental.ExperimentalNativeApi::class)
private fun isDebugBinary(): Boolean = kotlin.native.Platform.isDebugBinary

fun MainViewController() = ComposeUIViewController {
    installUnhandledExceptionHook()
    if (!platformInitDone) {
        platformInitDone = true
        // Modo capturas de tienda: sólo en builds de depuración (el binario de la App Store lo ignora).
        ScreenshotMode.enabled = isDebugBinary() &&
            platform.Foundation.NSProcessInfo.processInfo.arguments.contains("-screenshotMode")
        platform.Foundation.NSProcessInfo.processInfo.arguments.map { it.toString() }.firstOrNull { it.startsWith("screen=") }?.let { ScreenshotMode.screen = it.removePrefix("screen=") }
        onApplicationStartPlatformSpecific()
    }
    App()
}