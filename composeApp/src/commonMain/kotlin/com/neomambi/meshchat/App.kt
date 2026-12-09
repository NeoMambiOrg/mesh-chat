// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.neomambi.meshchat.theme.ThemeMode
import com.neomambi.meshchat.ui.HomeScaffold
import com.neomambi.meshchat.ui.adaptive.ProvideWindowLayout
import com.neomambi.meshchat.ui.theme.NeoMambiTheme
import com.neomambi.meshchat.viewmodel.MeshStateViewModel

@Composable
fun App() {
    val container = remember { AppContainer.init().also { if (ScreenshotMode.enabled) ScreenshotMode.seed(it) } }
    val viewModel = remember(container) { MeshStateViewModel(container) }

    val themeMode by container.themeController.mode.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    NeoMambiTheme(darkTheme = darkTheme) {
        ProvideWindowLayout { HomeScaffold(viewModel = viewModel) }
    }
}
