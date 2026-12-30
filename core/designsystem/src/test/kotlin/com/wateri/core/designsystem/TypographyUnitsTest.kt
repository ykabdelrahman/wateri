package com.wateri.core.designsystem

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnitType
import com.google.common.truth.Truth.assertWithMessage
import com.wateri.core.designsystem.theme.WateriTypography
import org.junit.Test

/** Guards release crash D3: Material lerps label styles, and em mixed with sp throws. */
class TypographyUnitsTest {
    private val wateri = WateriTypography.Default
    private val material = wateri.toMaterial()

    private val wateriStyles = mapOf(
        "numberHero" to wateri.numberHero, "numberLarge" to wateri.numberLarge,
        "numberMedium" to wateri.numberMedium, "headline" to wateri.headline, "title" to wateri.title,
        "titleSmall" to wateri.titleSmall, "body" to wateri.body, "bodySmall" to wateri.bodySmall,
        "label" to wateri.label, "labelSmall" to wateri.labelSmall, "caption" to wateri.caption,
        "pillLabel" to wateri.pillLabel,
    )

    private val materialStyles = mapOf(
        "displayLarge" to material.displayLarge, "displayMedium" to material.displayMedium,
        "displaySmall" to material.displaySmall, "headlineLarge" to material.headlineLarge,
        "headlineMedium" to material.headlineMedium, "headlineSmall" to material.headlineSmall,
        "titleLarge" to material.titleLarge, "titleMedium" to material.titleMedium,
        "titleSmall" to material.titleSmall, "bodyLarge" to material.bodyLarge,
        "bodyMedium" to material.bodyMedium, "bodySmall" to material.bodySmall,
        "labelLarge" to material.labelLarge, "labelMedium" to material.labelMedium,
        "labelSmall" to material.labelSmall,
    )

    @Test
    fun `every wateri style uses sp metrics`() = wateriStyles.forEach { (name, style) -> assertSpOnly(name, style) }

    @Test
    fun `every material slot is mapped with sp metrics and the bundled font`() =
        materialStyles.forEach { (name, style) ->
            assertSpOnly(name, style)
            assertWithMessage("$name fontFamily").that(style.fontFamily).isEqualTo(wateri.body.fontFamily)
        }

    @Test
    fun `tracking keeps its em value when expressed in sp`() {
        // numberHero: 52 sp at -0.02 em → -1.04 sp.
        assertWithMessage("numberHero tracking").that(wateri.numberHero.letterSpacing.value).isWithin(1e-4f).of(-1.04f)
    }

    private fun assertSpOnly(name: String, style: TextStyle) {
        listOf("letterSpacing" to style.letterSpacing, "fontSize" to style.fontSize, "lineHeight" to style.lineHeight)
            .forEach { (field, unit) ->
                assertWithMessage("$name.$field").that(unit.type).isAnyOf(TextUnitType.Sp, TextUnitType.Unspecified)
            }
    }
}
