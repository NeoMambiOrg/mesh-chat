// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.qr

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Live camera preview that reports the text of every QR code it decodes.
 *
 * Android uses CameraX with ZXing; iOS uses AVFoundation's built-in QR
 * detector. Neither depends on Google Play services. When camera access has
 * not been granted, [permissionDeniedView] is shown instead of the preview.
 */
@Composable
expect fun QrCameraScanner(
    modifier: Modifier,
    onCodeScanned: (String) -> Unit,
    permissionDeniedView: @Composable () -> Unit,
)
