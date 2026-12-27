package com.tapvault.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val TvColorScheme = darkColorScheme(
    primary = Tv.Accent,
    onPrimary = Tv.Bg,
    secondary = Tv.Accent2,
    onSecondary = Tv.Bg,
    background = Tv.Bg,
    onBackground = Tv.Text,
    surface = Tv.Surface,
    onSurface = Tv.Text,
    surfaceVariant = Tv.SurfaceStrong,
    outline = Tv.Stroke,
    error = Tv.Bad,
    onError = Tv.Bg
)

/**
 * Tight, confident type. Headlines carry negative tracking so they read as
 * one deliberate word; labels are widely tracked uppercase for structure.
 */
private val TvTypography = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.1.sp),
    labelSmall = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
)

@Composable
fun TapVaultTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // NFCVault is always dark — the monochrome contrast depends on it.
    MaterialTheme(
        colorScheme = TvColorScheme,
        typography = TvTypography,
        content = content
    )
}
