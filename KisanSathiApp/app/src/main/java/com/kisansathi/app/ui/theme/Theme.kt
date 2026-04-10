package com.kisansathi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimaryLight,
    primaryContainer = SecondaryGreenLight,
    onPrimaryContainer = PrimaryGreenDark,
    secondary = SecondaryGreen,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryGreenLight,
    onSecondaryContainer = PrimaryGreenDark,
    tertiary = AccentYellow,
    onTertiary = OnBackgroundLight,
    tertiaryContainer = AccentYellowLight,
    onTertiaryContainer = OnBackgroundLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = OnPrimaryLight,
    errorContainer = ErrorRedLight,
    onErrorContainer = ErrorRed,
    outline = SecondaryGreenDark
)

@Composable
fun KisanSathiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = KisanSathiTypography,
        shapes = KisanSathiShapes,
        content = content
    )
}
