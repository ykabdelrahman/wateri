package com.wateri.core.designsystem.theme

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.wateri.core.designsystem.R
import com.wateri.core.model.appearance.ThemeId

/** Accent set of one colour theme, for light and dark. Neutrals are shared by every theme. */
data class ThemeAccent(
    val id: ThemeId,
    @param:StringRes val nameRes: Int,
    val primaryLight: Color,
    val primaryDark: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val water: Color,
    val containerLight: Color,
    val containerDark: Color,
)

/** The four colour themes. Unknown ids fall back to [OCEAN]. */
object WateriThemes {
    val OCEAN = ThemeAccent(
        id = ThemeId("ocean"),
        nameRes = R.string.ds_theme_ocean,
        primaryLight = Color(0xFF006C9E),
        primaryDark = Color(0xFF6CCBF5),
        gradientStart = Color(0xFF0077AD),
        gradientEnd = Color(0xFF006796),
        water = Color(0xFF18AEED),
        containerLight = Color(0xFFD9F1FC),
        containerDark = Color(0xFF0F4460),
    )
    val MINT = ThemeAccent(
        id = ThemeId("mint"),
        nameRes = R.string.ds_theme_mint,
        primaryLight = Color(0xFF006655),
        primaryDark = Color(0xFF6BEBD4),
        gradientStart = Color(0xFF007F6C),
        gradientEnd = Color(0xFF006658),
        water = Color(0xFF11B9A1),
        containerLight = Color(0xFFD6F6EE),
        containerDark = Color(0xFF123F3E),
    )
    val CORAL = ThemeAccent(
        id = ThemeId("coral"),
        nameRes = R.string.ds_theme_coral,
        primaryLight = Color(0xFFAF3629),
        primaryDark = Color(0xFFFFA896),
        gradientStart = Color(0xFFD43D2B),
        gradientEnd = Color(0xFFB83224),
        water = Color(0xFFFF785B),
        containerLight = Color(0xFFFFE9DE),
        containerDark = Color(0xFF512F31),
    )
    val GRAPE = ThemeAccent(
        id = ThemeId("grape"),
        nameRes = R.string.ds_theme_grape,
        primaryLight = Color(0xFF6841B1),
        primaryDark = Color(0xFFCFACFF),
        gradientStart = Color(0xFF7850CB),
        gradientEnd = Color(0xFF6336B9),
        water = Color(0xFF976EE8),
        containerLight = Color(0xFFF0E9FF),
        containerDark = Color(0xFF41335B),
    )

    val all: List<ThemeAccent> = listOf(OCEAN, MINT, CORAL, GRAPE)

    fun accent(id: ThemeId): ThemeAccent = all.firstOrNull { it.id == id } ?: OCEAN

    fun colors(accent: ThemeAccent, dark: Boolean): WateriColors = if (dark) darkColors(accent) else lightColors(accent)

    private fun lightColors(a: ThemeAccent) = WateriColors(
        background = Color(0xFFF2F7FB),
        surface = Color.White,
        surfaceVariant = Color(0xFFE2EDF5),
        card = Color(0xFFFFFFFF),
        outline = Color(0xFFC6D9E6),
        divider = Color(0xFFE3EDF4),
        primary = a.primaryLight,
        primaryGradientStart = a.gradientStart,
        primaryGradientEnd = a.gradientEnd,
        primaryContainer = a.containerLight,
        onPrimary = Color.White,
        onGradient = Color.White,
        text = Color(0xFF112E48),
        textMuted = Color(0xFF49647A),
        textSubtle = Color(0xFF667F95),
        success = Color(0xFF077453),
        warning = Color(0xFF895001),
        danger = Color(0xFFBC3040),
        water = a.water,
        track = Color(0xFFD9E8F2),
        scrim = Color(0x66112E48),
        isDark = false,
    )

    private fun darkColors(a: ThemeAccent) = WateriColors(
        background = Color(0xFF0C1D30),
        surface = Color(0xFF162E46),
        surfaceVariant = Color(0xFF203D55),
        card = Color(0xFF162E46),
        outline = Color(0xFF35516A),
        divider = Color(0xFF244057),
        primary = a.primaryDark,
        primaryGradientStart = a.gradientStart,
        primaryGradientEnd = a.gradientEnd,
        primaryContainer = a.containerDark,
        // The dark theme's primaries are light tints: white on them is ~2.3:1, ink is 7:1 or better.
        onPrimary = Color(0xFF0C1D30),
        onGradient = Color.White,
        text = Color(0xFFF0F8FF),
        textMuted = Color(0xFFAFCADE),
        textSubtle = Color(0xFF8BA8C0),
        success = Color(0xFF6AE7BB),
        warning = Color(0xFFFFCA66),
        danger = Color(0xFFFF9398),
        water = a.water,
        track = Color(0xFF29465E),
        scrim = Color(0xAB041326),
        isDark = true,
    )
}
