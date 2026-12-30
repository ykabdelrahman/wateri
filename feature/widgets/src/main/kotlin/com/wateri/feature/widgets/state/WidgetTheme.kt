package com.wateri.feature.widgets.state

import androidx.annotation.ColorInt
import androidx.compose.ui.graphics.toArgb
import com.wateri.core.designsystem.theme.WateriThemes
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.ThemeId

/** The colour roles widgets use, resolved from the design-system theme as ARGB ints. */
data class WidgetPalette(
    @ColorInt val card: Int,
    @ColorInt val surfaceVariant: Int,
    @ColorInt val text: Int,
    @ColorInt val textMuted: Int,
    @ColorInt val primary: Int,
    @ColorInt val primaryContainer: Int,
    @ColorInt val water: Int,
    @ColorInt val track: Int,
    @ColorInt val success: Int,
) {
    companion object {
        fun of(themeId: ThemeId, dark: Boolean): WidgetPalette {
            val c = WateriThemes.colors(WateriThemes.accent(themeId), dark)
            return WidgetPalette(
                card = c.card.toArgb(),
                surfaceVariant = c.surfaceVariant.toArgb(),
                text = c.text.toArgb(),
                textMuted = c.textMuted.toArgb(),
                primary = c.primary.toArgb(),
                primaryContainer = c.primaryContainer.toArgb(),
                water = c.water.toArgb(),
                track = c.track.toArgb(),
                success = c.success.toArgb(),
            )
        }
    }
}

/**
 * Light and dark palettes of the user's theme plus their dark-mode choice. With [DarkMode.SYSTEM]
 * the Glance views carry both (day/night providers) so the launcher can switch without a refresh.
 */
data class WidgetTheme(val darkMode: DarkMode, val light: WidgetPalette, val dark: WidgetPalette) {
    /** The palette for bitmaps, which cannot switch by themselves; [systemNight] = current uiMode. */
    fun resolve(systemNight: Boolean): WidgetPalette = when (darkMode) {
        DarkMode.SYSTEM -> if (systemNight) dark else light
        DarkMode.LIGHT -> light
        DarkMode.DARK -> dark
    }

    companion object {
        fun of(themeId: ThemeId, darkMode: DarkMode): WidgetTheme =
            WidgetTheme(darkMode, WidgetPalette.of(themeId, dark = false), WidgetPalette.of(themeId, dark = true))
    }
}
