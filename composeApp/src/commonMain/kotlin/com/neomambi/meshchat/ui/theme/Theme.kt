// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightScheme = lightColorScheme(
    primary             = NeoMambiColors.Green700,
    onPrimary           = NeoMambiColors.Neutral0,
    primaryContainer    = NeoMambiColors.Green100,
    onPrimaryContainer  = NeoMambiColors.Green900,
    secondary           = NeoMambiColors.Green600,
    onSecondary         = NeoMambiColors.Neutral0,
    secondaryContainer  = NeoMambiColors.Green50,
    onSecondaryContainer = NeoMambiColors.Green800,
    tertiary            = NeoMambiColors.Coral500,
    onTertiary          = NeoMambiColors.Neutral0,
    tertiaryContainer   = NeoMambiColors.Coral200,
    onTertiaryContainer = NeoMambiColors.Neutral900,
    // Neutrales de la app principal de Neo Mambí: fondo casi blanco, superficies
    // apenas azuladas y rayas finas grises, para que se vea de la misma familia.
    background          = Color(0xFFFEFEFE),
    onBackground        = Color(0xFF1A1C1E),
    surface             = Color(0xFFFEFEFE),
    onSurface           = Color(0xFF1A1C1E),
    surfaceVariant      = Color(0xFFF5F7FA),
    onSurfaceVariant    = Color(0xFF42474E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer    = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE9EEF3),
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline             = Color(0xFF72777F),
    outlineVariant      = Color(0xFFE5E7EB),
    error               = NeoMambiColors.Error,
    onError             = NeoMambiColors.OnError,
    errorContainer      = NeoMambiColors.ErrorContainer,
    onErrorContainer    = NeoMambiColors.OnErrorContainer,
)

private val DarkScheme = darkColorScheme(
    primary             = NeoMambiColors.Green400,
    onPrimary           = NeoMambiColors.Green900,
    primaryContainer    = NeoMambiColors.Green800,
    onPrimaryContainer  = NeoMambiColors.Green100,
    secondary           = NeoMambiColors.Green200,
    onSecondary         = NeoMambiColors.Green900,
    secondaryContainer  = NeoMambiColors.Green700,
    onSecondaryContainer = NeoMambiColors.Green100,
    tertiary            = NeoMambiColors.Coral200,
    onTertiary          = NeoMambiColors.Neutral900,
    tertiaryContainer   = NeoMambiColors.Coral500,
    onTertiaryContainer = NeoMambiColors.Neutral0,
    background          = Color(0xFF121212),
    onBackground        = Color(0xFFE6E1E5),
    surface             = Color(0xFF1E1E1E),
    onSurface           = Color(0xFFE6E1E5),
    surfaceVariant      = Color(0xFF2C2C2C),
    onSurfaceVariant    = Color(0xFFC4C7C5),
    surfaceContainerLowest = Color(0xFF121212),
    surfaceContainerLow = Color(0xFF1A1A1A),
    surfaceContainer    = Color(0xFF262626),
    surfaceContainerHigh = Color(0xFF2C2C2C),
    surfaceContainerHighest = Color(0xFF363636),
    outline             = Color(0xFF8E918F),
    outlineVariant      = Color(0xFF3A3D42),
    error               = NeoMambiColors.Error,
    onError             = NeoMambiColors.OnError,
    errorContainer      = NeoMambiColors.ErrorContainer,
    onErrorContainer    = NeoMambiColors.OnErrorContainer,
)

private val NeoMambiTypography = Typography(
    displayLarge   = TextStyle(fontSize = 57.sp, lineHeight = 64.sp, fontWeight = FontWeight.Normal),
    displayMedium  = TextStyle(fontSize = 45.sp, lineHeight = 52.sp, fontWeight = FontWeight.Normal),
    displaySmall   = TextStyle(fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.Normal),
    headlineLarge  = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall  = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    titleLarge     = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium    = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleSmall     = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge      = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium     = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall      = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelLarge     = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium    = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall     = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

private val NeoMambiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small      = RoundedCornerShape(10.dp),
    medium     = RoundedCornerShape(14.dp),
    large      = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NeoMambiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = NeoMambiTypography,
        shapes = NeoMambiShapes,
        content = content,
    )
}
