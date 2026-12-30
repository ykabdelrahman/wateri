package com.wateri.core.common.format

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.ml
import java.util.Locale
import org.junit.Test

class VolumeFormatterTest {
    private val us = Locale.US

    @Test
    fun `millilitres are whole and grouped`() {
        assertThat(VolumeFormatter.format(2_700.ml, VolumeUnit.ML, us)).isEqualTo("2,700 ml")
        assertThat(VolumeFormatter.format(Milliliters(249.6), VolumeUnit.ML, us)).isEqualTo("250 ml")
    }

    @Test
    fun `litres keep up to two decimals without trailing zeros`() {
        assertThat(VolumeFormatter.format(2_700.ml, VolumeUnit.L, us)).isEqualTo("2.7 L")
        assertThat(VolumeFormatter.format(2_000.ml, VolumeUnit.L, us)).isEqualTo("2 L")
        assertThat(VolumeFormatter.format(1_234.ml, VolumeUnit.L, us)).isEqualTo("1.23 L")
    }

    @Test
    fun `ounces keep one decimal`() {
        assertThat(VolumeFormatter.format(2_700.ml, VolumeUnit.US_OZ, us)).isEqualTo("91.3 oz")
        assertThat(VolumeFormatter.format(2_700.ml, VolumeUnit.UK_OZ, us)).isEqualTo("95 fl oz")
    }

    @Test
    fun `respects locale separators`() {
        assertThat(VolumeFormatter.format(2_700.ml, VolumeUnit.L, Locale.GERMANY)).isEqualTo("2,7 L")
        assertThat(VolumeFormatter.formatNumber(2_700.ml, VolumeUnit.ML, Locale.GERMANY)).isEqualTo("2.700")
    }
}
