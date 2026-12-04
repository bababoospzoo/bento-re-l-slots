package com.Lokkizi4.Peqcub.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NeonColorScheme = darkColorScheme(
    primary = NeonPrimary,
    onPrimary = TextPrimary,
    primaryContainer = NeonPrimaryDeep,
    onPrimaryContainer = TextPrimary,
    secondary = NeonSecondary,
    onSecondary = NeonBase,
    secondaryContainer = NeonSurfaceAlt,
    onSecondaryContainer = NeonSecondary,
    tertiary = SymbolKey,
    onTertiary = NeonBase,
    background = NeonBase,
    onBackground = TextPrimary,
    surface = NeonSurface,
    onSurface = TextPrimary,
    surfaceVariant = NeonSurfaceLow,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    outlineVariant = NeonSecondary,
    error = NeonPrimary,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NeonColorScheme,
        typography = AppTypography,
        content = content
    )
}
