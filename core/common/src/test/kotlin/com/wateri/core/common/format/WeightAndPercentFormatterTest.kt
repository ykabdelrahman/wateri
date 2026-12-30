package com.wateri.core.common.format

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.unit.WeightUnit
import java.util.Locale
import org.junit.Test

class WeightAndPercentFormatterTest {
    @Test
    fun `weight converts from kilograms`() {
        assertThat(WeightFormatter.format(70.2, WeightUnit.KG, Locale.US)).isEqualTo("70.2 kg")
        assertThat(WeightFormatter.format(70.2, WeightUnit.LB, Locale.US)).isEqualTo("154.8 lb")
    }

    @Test
    fun `percent rounds and allows overachieving`() {
        assertThat(PercentFormatter.format(0.454, Locale.US)).isEqualTo("45%")
        assertThat(PercentFormatter.format(1.2, Locale.US)).isEqualTo("120%")
        assertThat(PercentFormatter.format(-0.1, Locale.US)).isEqualTo("0%")
    }

    @Test
    fun `isolated percent stays 13 percent inside an Arabic sentence`() {
        val arabic = Locale.forLanguageTag("ar-u-nu-latn")
        val percent = PercentFormatter.formatIsolated(0.13, arabic)
        // LRI … PDI: the RTL paragraph can no longer move the sign in front of the number ("%13").
        assertThat(percent).isEqualTo("\u206613%\u2069")
        assertThat(PercentFormatter.formatIsolated(0.13, Locale.US).filter { it.isLetterOrDigit() || it == '%' })
            .isEqualTo("13%")
    }
}
