package com.wateri.core.common.locale

import com.google.common.truth.Truth.assertThat
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.util.Locale
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Robolectric for `android.icu`, which the JVM stubs do not implement. */
@RunWith(RobolectricTestRunner::class)
class LocaleWeekTest {
    private val usDevice = Locale.forLanguageTag("en-US")
    private val noRegion = Locale.forLanguageTag("en")

    private fun weekend(tag: String, device: Locale = noRegion) = LocaleWeek.weekend(Locale.forLanguageTag(tag), device)

    private fun firstDay(tag: String, device: Locale = noRegion) =
        LocaleWeek.firstDayOfWeek(Locale.forLanguageTag(tag), device)

    @Test
    fun `en-US rests on Saturday and Sunday and starts on Sunday`() {
        assertThat(weekend("en-US")).containsExactly(SATURDAY, SUNDAY)
        assertThat(firstDay("en-US")).isEqualTo(SUNDAY)
    }

    @Test
    fun `ar-JO and ar-EG rest on Friday and Saturday and start on Saturday`() {
        assertThat(weekend("ar-JO-u-nu-latn")).containsExactly(FRIDAY, SATURDAY)
        assertThat(weekend("ar-EG")).containsExactly(FRIDAY, SATURDAY)
        assertThat(firstDay("ar-JO-u-nu-latn")).isEqualTo(SATURDAY)
        assertThat(firstDay("ar-EG")).isEqualTo(SATURDAY)
    }

    @Test
    fun `plain ar borrows the device region`() {
        assertThat(weekend("ar-u-nu-latn", device = Locale.forLanguageTag("ar-JO"))).containsExactly(FRIDAY, SATURDAY)
        assertThat(weekend("ar-u-nu-latn", device = Locale.forLanguageTag("en-JO"))).containsExactly(FRIDAY, SATURDAY)
        assertThat(weekend("ar-u-nu-latn", device = usDevice)).containsExactly(SATURDAY, SUNDAY)
    }

    @Test
    fun `no region anywhere falls back to Saturday and Sunday`() {
        assertThat(weekend("ar")).isEqualTo(LocaleWeek.DEFAULT_WEEKEND)
        assertThat(firstDay("ar")).isEqualTo(LocaleWeek.DEFAULT_FIRST_DAY)
    }

    @Test
    fun `an unknown region uses the world default`() {
        assertThat(weekend("xx-ZZ")).containsExactly(SATURDAY, SUNDAY)
        assertThat(firstDay("xx-ZZ")).isEqualTo(MONDAY)
    }

    @Test
    fun `a one-day weekend is a single day`() {
        assertThat(weekend("hi-IN")).containsExactly(SUNDAY)
    }

    @Test
    fun `withRegion keeps an explicit region and its extensions`() {
        val jo = Locale.forLanguageTag("ar-JO-u-nu-latn")
        assertThat(LocaleWeek.withRegion(jo, usDevice)).isEqualTo(jo)
        assertThat(LocaleWeek.withRegion(Locale.forLanguageTag("ar-u-nu-latn"), usDevice)!!.toLanguageTag())
            .isEqualTo("ar-US-u-nu-latn")
        assertThat(LocaleWeek.withRegion(Locale.forLanguageTag("ar"), noRegion)).isNull()
    }
}
