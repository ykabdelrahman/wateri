package com.wateri.core.designsystem

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.component.NumberPadKey
import com.wateri.core.designsystem.component.applyTo
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriThemes
import com.wateri.core.designsystem.visual.FillLayer
import com.wateri.core.designsystem.visual.normalized
import com.wateri.core.model.appearance.ThemeId
import org.junit.Test

class DesignTokensTest {
    @Test
    fun `number pad appends digits and drops leading zeros`() {
        val typed = listOf(NumberPadKey.Digit(0), NumberPadKey.Digit(2), NumberPadKey.DoubleZero)
            .fold("") { acc, key -> key.applyTo(acc) }
        assertThat(typed).isEqualTo("200")
    }

    @Test
    fun `number pad backspace removes last digit and caps length`() {
        assertThat(NumberPadKey.Backspace.applyTo("250")).isEqualTo("25")
        assertThat(NumberPadKey.Backspace.applyTo("")).isEqualTo("")
        assertThat(NumberPadKey.DoubleZero.applyTo("9999", maxDigits = 5)).isEqualTo("99990")
    }

    @Test
    fun `palette has thirty distinct colours and round-trips hex`() {
        assertThat(DrinkPalette.colors).hasSize(30)
        assertThat(DrinkPalette.colors.toSet()).hasSize(30)
        assertThat(DrinkPalette.toHex(DrinkPalette.parseHex("#3498DB"))).isEqualTo("#3498db")
    }

    @Test
    fun `malformed hex falls back`() {
        assertThat(DrinkPalette.parseHex("blue", Color.Red)).isEqualTo(Color.Red)
        assertThat(DrinkPalette.parseHex("#12345", Color.Red)).isEqualTo(Color.Red)
    }

    @Test
    fun `unknown theme falls back to ocean`() {
        assertThat(WateriThemes.accent(ThemeId("nope"))).isEqualTo(WateriThemes.OCEAN)
        assertThat(WateriThemes.accent(ThemeId("grape"))).isEqualTo(WateriThemes.GRAPE)
        assertThat(WateriThemes.all.map { it.id.value }).containsExactly("ocean", "mint", "coral", "grape")
    }

    @Test
    fun `icons cover the contract keys and fall back for unknown keys`() {
        val required = listOf(
            "small_water", "large_cup", "bottle", "mug", "glass", "coffee", "tea", "juice", "smoothie",
            "milk", "soda", "sports", "energy",
        )
        assertThat(WateriIcons.drinkKeys).containsAtLeastElementsIn(required)
        // Alcohol is retired: no picker offers it, but old cups and logs still draw their own icon.
        assertThat(WateriIcons.drinkKeys).containsNoneIn(WateriIcons.retiredKeys)
        WateriIcons.retiredKeys.forEach { assertThat(WateriIcons.canonicalKey(it)).isEqualTo(it) }
        assertThat(WateriIcons.drinkKeys.size).isAtLeast(25)
        assertThat(WateriIcons.forKey("missing")).isEqualTo(WateriIcons.forKey(WateriIcons.DEFAULT_KEY))
    }

    @Test
    fun `original app icon keys resolve to wateri icons`() {
        assertThat(WateriIcons.canonicalKey("small_cappuccino")).isEqualTo("coffee")
        assertThat(WateriIcons.canonicalKey("small_beer")).isEqualTo("beer")
        assertThat(WateriIcons.canonicalKey("small_water")).isEqualTo("small_water")
        assertThat(WateriIcons.canonicalKey("small_unknown")).isEqualTo(WateriIcons.DEFAULT_KEY)
        assertThat(WateriIcons.canonicalKey(null)).isEqualTo(WateriIcons.DEFAULT_KEY)
    }

    @Test
    fun `fill layers normalise and drop empty bands`() {
        val layers = listOf(
            FillLayer(Color.Blue, 3f),
            FillLayer(Color.Red, 0f),
            FillLayer(Color.Green, 1f),
        ).normalized()
        assertThat(layers.map { it.color }).containsExactly(Color.Blue, Color.Green).inOrder()
        assertThat(layers.map { it.fraction }).containsExactly(0.75f, 0.25f).inOrder()
        assertThat(listOf(FillLayer(Color.Blue, 0f)).normalized()).isEmpty()
    }
}
