package com.wateri.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Semantic colour roles. Screens read roles (`text`, `card`, `primary`…), never raw hex, so light,
 * dark and the four accent themes all resolve from one place.
 */
@Immutable
data class WateriColors(
    /** Screen background: a near-white tinted toward the water hue, never warm cream. */
    val background: Color,
    /** Raised surface used by toolbars and trays. */
    val surface: Color,
    /** Resting fill of unselected options, chips, number-pad keys. */
    val surfaceVariant: Color,
    /** Raised content: rows, cards, sheets. */
    val card: Color,
    val outline: Color,
    val divider: Color,
    val primary: Color,
    val primaryGradientStart: Color,
    val primaryGradientEnd: Color,
    /** Tinted wash for selected controls and icon wells. */
    val primaryContainer: Color,
    /** Content on solid [primary] (checks, selected time digits, the weekday strip). */
    val onPrimary: Color,
    /** Content on [primaryBrush]: white in both themes, as the gradient is the same deep accent. */
    val onGradient: Color,
    val text: Color,
    val textMuted: Color,
    /** Placeholders, chevrons and disabled labels only; 3:1 (icon/large-text level), never body copy. */
    val textSubtle: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    /** Default water colour of the fill visuals and the default cup. */
    val water: Color,
    /** Empty (not yet filled) part of rings and progress bars. */
    val track: Color,
    /** Modal scrim behind sheets. */
    val scrim: Color,
    val isDark: Boolean,
) {
    /** Diagonal light→deep gradient of primary buttons and the add FAB. */
    val primaryBrush: Brush
        get() = Brush.linearGradient(listOf(primaryGradientStart, primaryGradientEnd))
}

val LocalWateriColors = staticCompositionLocalOf { WateriThemes.colors(WateriThemes.OCEAN, dark = false) }
