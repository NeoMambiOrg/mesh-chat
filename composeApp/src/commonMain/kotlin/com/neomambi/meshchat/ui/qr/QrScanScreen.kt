// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.qr

import com.neomambi.meshchat.ui.icons.Close
import com.neomambi.meshchat.ui.icons.NmIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Pantalla a pantalla completa con la cámara para escanear un QR de contacto.
 *
 *  - El callback [onScanned] se invoca una sola vez con el contenido crudo del QR
 *    (la responsabilidad de parsear `ContactShareUrl` y reaccionar vive en
 *    el caller).
 *  - Si el usuario no ha concedido CAMERA, se muestra una vista alternativa
 *    con instrucciones; el caller debe haber pedido el permiso antes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScanScreen(
    onScanned: (String) -> Unit,
    onClose: () -> Unit,
) {
    var alreadyHandled by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text("Escanear código", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = NmIcons.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White,
                ),
            )
        },
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .background(Color.Black),
        ) {
            QrCameraScanner(
                modifier = Modifier.fillMaxSize(),
                onCodeScanned = { raw ->
                    if (!alreadyHandled) {
                        alreadyHandled = true
                        onScanned(raw)
                    }
                },
                permissionDeniedView = { PermissionDeniedView(onClose) },
            )
            ScanFrame(Modifier.align(Alignment.Center))
            Text(
                text = "Apunta al QR de la otra persona",
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp, start = 24.dp, end = 24.dp)
                    .fillMaxWidth(),
            )
        }
    }
}

/** Square guide drawn over the preview, like the overlay the old scanner showed. */
@Composable
private fun ScanFrame(modifier: Modifier) {
    Box(
        modifier = modifier
            .size(240.dp)
            .border(width = 2.dp, color = Color.White, shape = RoundedCornerShape(16.dp)),
    )
}

@Composable
private fun PermissionDeniedView(onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Sin permiso de cámara",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "Concede el permiso de cámara en los Ajustes del sistema para " +
                "escanear códigos de otros usuarios.",
            color = Color.White,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 12.dp),
        )
        TextButton(onClick = onClose, modifier = Modifier.padding(top = 16.dp)) {
            Text("Volver", color = Color.White)
        }
    }
}
