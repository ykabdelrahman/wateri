package com.wateri.core.common.locale

import com.google.common.truth.Truth.assertThat
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.ml
import java.text.DecimalFormatSymbols
import java.util.Locale
import org.junit.Test

class AppLocalesTest {
    @Test
    fun `arabic gets latin digits`() {
        val arabic = AppLocales.latinDigits(Locale.forLanguageTag("ar"))
        assertThat(arabic.language).isEqualTo("ar")
        assertThat(DecimalFormatSymbols.getInstance(arabic).zeroDigit).isEqualTo('0')
        // The grouping mark differs between ICU and the JDK; the digits must be 0-9.
        assertThat(VolumeFormatter.formatNumber(2_700.ml, VolumeUnit.ML, arabic)).matches("2\\D?700")
    }

    @Test
    fun `latin-digit languages and explicit choices are left alone`() {
        assertThat(AppLocales.latinDigits(Locale.ENGLISH)).isEqualTo(Locale.ENGLISH)
        val eastern = Locale.forLanguageTag("ar-u-nu-arab")
        assertThat(AppLocales.latinDigits(eastern)).isEqualTo(eastern)
    }
}
