package com.rexomi.tv.core.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

private val RexomiDarkColorScheme = darkColorScheme(
    primary = RexomiColors.Primary,
    onPrimary = RexomiColors.Background,
    secondary = RexomiColors.Secondary,
    onSecondary = RexomiColors.Text,
    tertiary = RexomiColors.Accent,
    onTertiary = RexomiColors.Background,
    background = RexomiColors.Background,
    onBackground = RexomiColors.Text,
    surface = RexomiColors.Surface1,
    onSurface = RexomiColors.Text,
    surfaceVariant = RexomiColors.Surface2,
    onSurfaceVariant = RexomiColors.Text,
    error = RexomiColors.Error,
    onError = RexomiColors.Background,
    border = RexomiColors.FocusRing,
)

@Composable
fun RexomiTVTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RexomiDarkColorScheme,
        typography = RexomiTypography,
        content = content,
    )
}
