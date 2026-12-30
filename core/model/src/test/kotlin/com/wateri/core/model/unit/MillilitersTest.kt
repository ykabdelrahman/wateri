package com.wateri.core.model.unit

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MillilitersTest {
    @Test
    fun `converts to and from US ounces`() {
        val oz = Milliliters(2_700.0).toUnit(VolumeUnit.US_OZ)
        assertThat(oz).isWithin(0.01).of(91.30)
        assertThat(Milliliters.of(oz, VolumeUnit.US_OZ).value).isWithin(1e-9).of(2_700.0)
    }

    @Test
    fun `converts to litres and UK ounces`() {
        assertThat(1_500.ml.toUnit(VolumeUnit.L)).isEqualTo(1.5)
        assertThat(Milliliters.of(10.0, VolumeUnit.UK_OZ).value).isWithin(1e-9).of(284.131)
    }

    @Test
    fun `arithmetic and clamping`() {
        assertThat(250.ml + 500.ml).isEqualTo(750.ml)
        assertThat((250.ml - 500.ml).coerceAtLeastZero()).isEqualTo(Milliliters.ZERO)
        assertThat(500.ml * 0.9).isEqualTo(Milliliters(450.0))
        assertThat(1_350.ml / 2_700.ml).isEqualTo(0.5)
    }

    @Test
    fun `pounds convert with the original factor`() {
        assertThat(WeightUnit.LB.toKilograms(156.0)).isWithin(1e-6).of(156.0 / 2.2046)
        assertThat(WeightUnit.LB.fromKilograms(70.2)).isWithin(1e-6).of(70.2 * 2.2046)
    }
}
