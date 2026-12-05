package com.shahabtech.measuremyland.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Read the active palette anywhere: `AppTheme.colors.green` etc. */
val LocalAppPalette = staticCompositionLocalOf { LightPalette }

object AppTheme {
    val colors: AppPalette
        @Composable get() = LocalAppPalette.current
}

/**
 * App theme. [dark] follows the user's choice (system / light / dark) from
 * the Settings screen, stored in the settings store.
 */
@Composable
fun MeasureMyLandTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) {
        darkColorScheme(
            primary = palette.blue, onPrimary = palette.onPrimary,
            secondary = palette.green, onSecondary = palette.onPrimary,
            tertiary = palette.gold, error = palette.magenta,
            background = palette.background, onBackground = palette.ink,
            surface = palette.surface, onSurface = palette.ink,
            surfaceVariant = palette.surfaceAlt, onSurfaceVariant = palette.inkSoft,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.blue, onPrimary = palette.onPrimary,
            secondary = palette.green, onSecondary = palette.onPrimary,
            tertiary = palette.gold, error = palette.magenta,
            background = palette.background, onBackground = palette.ink,
            surface = palette.surface, onSurface = palette.ink,
            surfaceVariant = palette.surfaceAlt, onSurfaceVariant = palette.inkSoft,
            outline = palette.border
        )
    }
    // Tahoma-like body and Trebuchet-like headings, matching the shared theme:
    // Android has no Tahoma, so the platform sans is used with the same
    // weight/size relationships as the web theme.
    val type = Typography(
        headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 22.sp),
        titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 19.sp),
        titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
        bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontSize = 15.sp),
        bodyMedium = TextStyle(fontFamily = FontFamily.Default, fontSize = 13.5.sp),
        labelLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    )
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = scheme, typography = type, content = content)
    }
}
