package com.wateri.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertWithMessage
import com.wateri.core.designsystem.theme.WateriColors
import com.wateri.core.designsystem.theme.WateriThemes
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import org.junit.Test

/**
 * WCAG 2.x AA for every accent theme in light and dark: 4.5:1 for body and label text, 3:1 for large text
 * (hero numbers, the 19 sp bold pill label) and icons, each on the background it is actually drawn on.
 */
class ContrastTest {
    private val palettes: List<Pair<String, WateriColors>> = WateriThemes.all.flatMap { accent ->
        listOf(false, true).map { dark ->
            "${accent.id.value} ${if (dark) "dark" else "light"}" to WateriThemes.colors(accent, dark)
        }
    }

    @Test
    fun `body and label text reach 4_5 to 1`() = palettes.forEach { (name, c) ->
        val surfaces = listOf("background" to c.background, "card" to c.card, "surfaceVariant" to c.surfaceVariant)
        surfaces.forEach { (bg, color) ->
            assertRatio(name, "text on $bg", c.text, color, BODY)
            assertRatio(name, "textMuted on $bg", c.textMuted, color, BODY)
        }
        // Links, selected tabs, filter pills and secondary buttons.
        assertRatio(name, "primary on background", c.primary, c.background, BODY)
        assertRatio(name, "primary on card", c.primary, c.card, BODY)
        assertRatio(name, "primary on primaryContainer", c.primary, c.primaryContainer, BODY)
        // The primary button face and selected controls use different contrast pairs.
        assertRatio(name, "action label on button face", c.onGradient, c.primaryGradientStart, BODY)
        assertRatio(name, "onPrimary on primary", c.onPrimary, c.primary, BODY)
        listOf("success" to c.success, "warning" to c.warning, "danger" to c.danger).forEach { (role, color) ->
            assertRatio(name, "$role on background", color, c.background, BODY)
            assertRatio(name, "$role on card", color, c.card, BODY)
        }
    }

    @Test
    fun `large text and icons reach 3 to 1`() = palettes.forEach { (name, c) ->
        // Placeholder "0" of the amount displays, chevrons and drag handles.
        listOf("background" to c.background, "card" to c.card, "surfaceVariant" to c.surfaceVariant)
            .forEach { (bg, color) -> assertRatio(name, "textSubtle on $bg", c.textSubtle, color, LARGE) }
        // The accent swatch in the design gallery uses the full gradient.
        for (step in 3..7) {
            val t = step / 10f
            val under = srgbLerp(c.primaryGradientStart, c.primaryGradientEnd, t)
            assertRatio(name, "onGradient on gradient at $t", c.onGradient, under, LARGE)
        }
        assertRatio(name, "primary icon on primaryContainer", c.primary, c.primaryContainer, LARGE)
    }

    private fun assertRatio(theme: String, pair: String, fg: Color, bg: Color, minimum: Double) {
        val ratio = contrast(fg, bg)
        assertWithMessage("$theme: $pair is ${(ratio * 100).roundToInt() / 100.0}:1, needs $minimum:1")
            .that(ratio)
            .isAtLeast(minimum)
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    /** Gradients are drawn in gamma-encoded sRGB, unlike Compose's Oklab `lerp`. */
    private fun srgbLerp(a: Color, b: Color, t: Float) = Color(
        red = a.red + (b.red - a.red) * t,
        green = a.green + (b.green - a.green) * t,
        blue = a.blue + (b.blue - a.blue) * t,
    )

    private companion object {
        const val BODY = 4.5
        const val LARGE = 3.0
    }
}
