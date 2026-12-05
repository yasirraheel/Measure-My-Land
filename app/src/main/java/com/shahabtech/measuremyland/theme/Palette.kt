package com.shahabtech.measuremyland.theme

import androidx.compose.ui.graphics.Color

/**
 * THE single source of truth for every color in the app.
 *
 * These are the locked brand colors shared with the web theme:
 * green #04E762, gold #F5B700, blue #00A1E4, magenta #DC0073, lime #89FC00,
 * plus the allowed supporting shades. Nothing outside this file may declare
 * a color value: change a color here and the whole app changes with it, in
 * both light and dark themes.
 *
 * Action color meanings are fixed:
 * blue = edit / view / primary, green = confirm / save / positive,
 * magenta = delete / danger.
 */
data class AppPalette(
    val green: Color,
    val greenDark: Color,
    val gold: Color,
    val goldSoft: Color,
    val blue: Color,
    val blueDark: Color,
    val blueSoft: Color,
    val magenta: Color,
    val magentaDark: Color,
    val magentaSoft: Color,
    val lime: Color,
    val ink: Color,
    val inkSoft: Color,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val border: Color,
    val onPrimary: Color,
    val scrim: Color,
    val isDark: Boolean
)

val LightPalette = AppPalette(
    green = Color(0xFF04E762),
    greenDark = Color(0xFF038C3F),
    gold = Color(0xFFF5B700),
    goldSoft = Color(0xFFF7D774),
    blue = Color(0xFF00A1E4),
    blueDark = Color(0xFF007BB0),
    blueSoft = Color(0xFF33B5EC),
    magenta = Color(0xFFDC0073),
    magentaDark = Color(0xFFB4005F),
    magentaSoft = Color(0xFFF06BA8),
    lime = Color(0xFF89FC00),
    ink = Color(0xFF053523),
    inkSoft = Color(0xFF07492E),
    background = Color(0xFFF2FDF4),
    surface = Color(0xFFFDFFFD),
    surfaceAlt = Color(0xFFEAFBF0),
    border = Color(0xFFF7D774),
    onPrimary = Color(0xFFFDFFFD),
    scrim = Color(0x6602180E),
    isDark = false
)

val DarkPalette = AppPalette(
    green = Color(0xFF04E762),
    greenDark = Color(0xFF2BE37F),
    gold = Color(0xFFF5B700),
    goldSoft = Color(0xFFF7D774),
    blue = Color(0xFF33B5EC),
    blueDark = Color(0xFF00A1E4),
    blueSoft = Color(0xFF33B5EC),
    magenta = Color(0xFFF06BA8),
    magentaDark = Color(0xFFDC0073),
    magentaSoft = Color(0xFFF06BA8),
    lime = Color(0xFF89FC00),
    ink = Color(0xFFF2FDF4),
    inkSoft = Color(0xFFBFE9CF),
    background = Color(0xFF02180E),
    surface = Color(0xFF053523),
    surfaceAlt = Color(0xFF07492E),
    border = Color(0xFF8A6D1F),
    onPrimary = Color(0xFF02180E),
    scrim = Color(0x99000000),
    isDark = true
)
