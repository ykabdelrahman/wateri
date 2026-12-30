package com.wateri.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnitType
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.wateri.core.designsystem.theme.ArabicFontFamily
import com.wateri.core.designsystem.theme.Figtree
import com.wateri.core.designsystem.theme.WateriTypography
import org.junit.Test

/** The Arabic UI swaps the family only: same sizes in sp, no tracking (it breaks cursive joins). */
class ArabicTypographyTest {
    private val latin = slots(WateriTypography.Default.toMaterial())
    private val arabic = slots(WateriTypography.Arabic.toMaterial())

    @Test
    fun `all 15 material slots keep the latin font sizes`() {
        assertThat(arabic.keys).hasSize(15)
        arabic.forEach { (name, style) ->
            assertWithMessage("$name fontSize").that(style.fontSize).isEqualTo(latin.getValue(name).fontSize)
        }
    }

    @Test
    fun `arabic slots use plex arabic with zero letter spacing in sp`() = arabic.forEach { (name, style) ->
        assertWithMessage("$name fontFamily").that(style.fontFamily).isEqualTo(ArabicFontFamily)
        assertWithMessage("$name letterSpacing unit").that(style.letterSpacing.type).isEqualTo(TextUnitType.Sp)
        assertWithMessage("$name letterSpacing").that(style.letterSpacing.value).isEqualTo(0f)
        assertWithMessage("$name lineHeight unit").that(style.lineHeight.type).isEqualTo(TextUnitType.Sp)
    }

    @Test
    fun `arabic display and headline slots are taller, the rest unchanged`() = arabic.forEach { (name, style) ->
        val latinLine = latin.getValue(name).lineHeight.value
        if (name.startsWith("display") || name.startsWith("headline")) {
            assertWithMessage("$name lineHeight").that(style.lineHeight.value).isGreaterThan(latinLine)
        } else {
            assertWithMessage("$name lineHeight").that(style.lineHeight.value).isEqualTo(latinLine)
        }
    }

    @Test
    fun `pill label is 19 sp bold in both scripts`() {
        val latinPill = WateriTypography.Default.pillLabel
        val arabicPill = WateriTypography.Arabic.pillLabel
        assertThat(latinPill.fontSize.value).isEqualTo(19f)
        assertThat(arabicPill.fontSize).isEqualTo(latinPill.fontSize)
        assertThat(arabicPill.fontWeight).isEqualTo(latinPill.fontWeight)
        assertThat(latinPill.letterSpacing.value).isWithin(1e-4f).of(0.1f)
        assertThat(arabicPill.letterSpacing.value).isEqualTo(0f)
    }

    @Test
    fun `language picks the family`() {
        assertThat(WateriTypography.forLanguage("ar").body.fontFamily).isEqualTo(ArabicFontFamily)
        assertThat(WateriTypography.forLanguage("en").body.fontFamily).isEqualTo(Figtree)
    }

    private fun slots(t: Typography): Map<String, TextStyle> = mapOf(
        "displayLarge" to t.displayLarge, "displayMedium" to t.displayMedium, "displaySmall" to t.displaySmall,
        "headlineLarge" to t.headlineLarge, "headlineMedium" to t.headlineMedium, "headlineSmall" to t.headlineSmall,
        "titleLarge" to t.titleLarge, "titleMedium" to t.titleMedium, "titleSmall" to t.titleSmall,
        "bodyLarge" to t.bodyLarge, "bodyMedium" to t.bodyMedium, "bodySmall" to t.bodySmall,
        "labelLarge" to t.labelLarge, "labelMedium" to t.labelMedium, "labelSmall" to t.labelSmall,
    )
}
