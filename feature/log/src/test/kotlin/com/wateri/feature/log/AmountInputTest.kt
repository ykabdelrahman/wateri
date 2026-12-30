package com.wateri.feature.log

import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.component.NumberPadKey
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import org.junit.Test

class AmountInputTest {
    @Test
    fun `litre users type millilitres`() {
        assertThat(AmountInput.padUnit(VolumeUnit.L)).isEqualTo(VolumeUnit.ML)
        assertThat(AmountInput.padUnit(VolumeUnit.US_OZ)).isEqualTo(VolumeUnit.US_OZ)
    }

    @Test
    fun `digits convert to millilitres in the pad unit`() {
        assertThat(AmountInput.toMilliliters("250", VolumeUnit.ML)).isEqualTo(Milliliters(250.0))
        assertThat(AmountInput.toMilliliters("8", VolumeUnit.US_OZ)!!.value).isWithin(1e-9).of(8 * 29.5735)
    }

    @Test
    fun `empty or zero is nothing to log`() {
        assertThat(AmountInput.toMilliliters("", VolumeUnit.ML)).isNull()
        assertThat(AmountInput.toMilliliters("0", VolumeUnit.ML)).isNull()
    }

    @Test
    fun `keys append, strip leading zeros and respect the digit cap`() {
        var digits = ""
        listOf(NumberPadKey.Digit(0), NumberPadKey.Digit(5), NumberPadKey.DoubleZero).forEach {
            digits = AmountInput.applyKey(digits, it, VolumeUnit.ML)
        }
        assertThat(digits).isEqualTo("500")
        digits =
            AmountInput.applyKey(
                AmountInput.applyKey(digits, NumberPadKey.DoubleZero, VolumeUnit.ML),
                NumberPadKey.Digit(1),
                VolumeUnit.ML,
            )
        assertThat(digits).isEqualTo("5000")
        assertThat(AmountInput.applyKey("12", NumberPadKey.Digit(3), VolumeUnit.US_OZ)).isEqualTo("123")
        assertThat(AmountInput.applyKey("123", NumberPadKey.Digit(4), VolumeUnit.US_OZ)).isEqualTo("123")
        assertThat(AmountInput.applyKey("123", NumberPadKey.Backspace, VolumeUnit.US_OZ)).isEqualTo("12")
    }

    @Test
    fun `existing volumes round to pad digits`() {
        assertThat(AmountInput.digitsFor(Milliliters(236.6), VolumeUnit.ML)).isEqualTo("237")
        assertThat(AmountInput.digitsFor(Milliliters(236.6), VolumeUnit.US_OZ)).isEqualTo("8")
    }

    @Test
    fun `new logs start at a glass`() {
        assertThat(AmountInput.defaultDigits(VolumeUnit.ML)).isEqualTo("250")
        assertThat(AmountInput.defaultDigits(VolumeUnit.UK_OZ)).isEqualTo("8")
    }
}
