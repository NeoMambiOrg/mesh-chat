// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import android.app.Application
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.neomambi.freedom.mesh.FreedomMesh
import com.neomambi.meshchat.platform.AndroidContextHolder
import com.neomambi.meshchat.platform.AndroidPermissionsController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Modo capturas de tienda: sólo en builds depurables, con
        // `am start -n com.neomambi.meshchat/.MainActivity --es screenshot chats|chat|peers|settings`.
        val debuggable = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        intent?.getStringExtra("screenshot")?.takeIf { debuggable }?.let {
            ScreenshotMode.enabled = true
            ScreenshotMode.screen = it
        }
        // Cablear el PermissionsController al ActivityResultLauncher antes de cualquier request.
        val perms = AppContainer.current.permissions
        if (perms is AndroidPermissionsController) perms.attachActivity(this)

        setContent {
            App()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        val perms = AppContainer.current.permissions
        if (perms is AndroidPermissionsController) perms.detachActivity()
    }
}

class AndroidApp : Application() {
    override fun onCreate() {
        super.onCreate()

        AndroidContextHolder.install(this)
        FreedomMesh.init(this)
        AppContainer.init()

        // Initialize WebView early to prevent ExceptionInInitializerError
        // This ensures WebView and its CookieManager are properly initialized
        try {
            WebView.setWebContentsDebuggingEnabled(false)
            // Create a temporary WebView to initialize the WebView provider
            WebView(this).destroy()
        } catch (e: Exception) {
            // Log the error but don't crash - some devices may have WebView issues
            e.printStackTrace()
        }

        AppInitializer.onApplicationStart()
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
