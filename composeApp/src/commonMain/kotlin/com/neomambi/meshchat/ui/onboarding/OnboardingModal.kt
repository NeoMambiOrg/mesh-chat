// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import neomambimeshchat.composeapp.generated.resources.Res
import neomambimeshchat.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.painterResource

/**
 * Modal de bienvenida que aparece al primer arranque (y en arranques
 * sucesivos hasta que el usuario marque "no volver a mostrar"). Diseñado
 * para que un usuario nuevo entienda en 5 segundos qué es esta app y
 * cómo llegar a la guía completa.
 *
 * Comportamiento del checkbox:
 *   - Default: **marcado** (asumimos que el modal es one-time).
 *   - Si el usuario lo desmarca, el modal volverá a aparecer en el
 *     próximo arranque.
 *
 * Persistencia: `SettingKey.ONBOARDING_DISMISSED`. La elección se
 * guarda al pulsar cualquier botón (cerrar o "Abrir guía").
 */
@Composable
fun OnboardingModal(
    onDismiss: (dontShowAgain: Boolean) -> Unit,
    onOpenHelp: (dontShowAgain: Boolean) -> Unit,
) {
    var dontShowAgain by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = { onDismiss(dontShowAgain) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 280.dp, max = 420.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Logo circular sobre fondo blanco para que el SVG con
                // gradiente rojo→azul se vea siempre, sin importar el tema.
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(Color.White, shape = RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(Res.drawable.logo),
                        contentDescription = "Neo Mambí",
                        modifier = Modifier.size(76.dp),
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Bienvenido a Neo Mambí",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Chat cifrado que funciona sin internet, a través " +
                        "de tu Bluetooth. Tus mensajes viajan directos entre " +
                        "teléfonos cercanos — nadie en el medio puede leerlos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Antes de empezar te recomendamos leer la guía. " +
                        "Explica cómo cifra, cómo verificar a tus contactos, " +
                        "y cómo armar una red sólida con vecinos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )

                Spacer(Modifier.height(20.dp))

                // Checkbox "no volver a mostrar"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { dontShowAgain = !dontShowAgain }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                    )
                    Text(
                        text = "No volver a mostrar esto",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Spacer(Modifier.height(12.dp))

                // CTA principal: abrir guía.
                Button(
                    onClick = { onOpenHelp(dontShowAgain) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = "Abrir guía",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Acción secundaria — sólo cerrar.
                OutlinedButton(
                    onClick = { onDismiss(dontShowAgain) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Empezar a usar la app")
                }
            }
        }
    }
}
