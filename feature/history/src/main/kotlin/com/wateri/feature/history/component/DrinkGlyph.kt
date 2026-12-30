package com.wateri.feature.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme

/** A drink icon in its own colour on a soft tint of it. */
@Composable
internal fun DrinkGlyph(icon: String, colorHex: String, modifier: Modifier = Modifier, size: Dp = 28.dp) {
    val tint = legibleDrinkTint(colorHex)
    Box(
        modifier.size(size).clip(WateriTheme.shapes.circle).background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        DrinkIllustration(icon, DrinkPalette.parseHex(colorHex, WateriTheme.colors.water), Modifier.size(size * 0.76f))
    }
}

/** A drink's colour, lifted toward white on dark surfaces when it would disappear (coffee, cola…). Same rule as Log. */
@Composable
internal fun legibleDrinkTint(hex: String): Color {
    val colors = WateriTheme.colors
    val tint = DrinkPalette.parseHex(hex, colors.water)
    return if (colors.isDark && tint.luminance() < MIN_LUMINANCE) lerp(tint, Color.White, LIFT) else tint
}

private const val MIN_LUMINANCE = 0.12f
private const val LIFT = 0.45f
