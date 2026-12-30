package com.wateri.core.common.locale

import android.content.Context
import android.content.res.Resources
import android.icu.util.Calendar
import android.icu.util.ULocale
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.DayOfWeek
import java.util.Locale
import javax.inject.Inject

/** The weekend and the first day of the week for the app locale, for code without a UI context. */
interface WeekendDays {
    fun weekend(): Set<DayOfWeek>

    fun firstDayOfWeek(): DayOfWeek
}

internal class AppLocaleWeekendDays @Inject constructor(@ApplicationContext private val context: Context) :
    WeekendDays {
    override fun weekend() = LocaleWeek.weekend(AppLocales.locale(context))

    override fun firstDayOfWeek() = LocaleWeek.firstDayOfWeek(AppLocales.locale(context))
}

/**
 * Week data from ICU (CLDR): `ar-JO` rests on Friday and Saturday, `en-US` on Saturday and Sunday. ICU needs a
 * region, so a locale without one (`ar`, the app language picked on its own) borrows the device's region; with no
 * region at all, or when ICU fails, the weekend is Saturday and Sunday and the week starts on Sunday.
 */
object LocaleWeek {
    val DEFAULT_WEEKEND: Set<DayOfWeek> = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
    val DEFAULT_FIRST_DAY: DayOfWeek = DayOfWeek.SUNDAY

    fun weekend(locale: Locale, device: Locale = deviceLocale()): Set<DayOfWeek> {
        val data = weekData(locale, device) ?: return DEFAULT_WEEKEND
        val onset = dayOf(data.weekendOnset)
        val cease = dayOf(data.weekendCease)
        return List(DayOfWeek.entries.size) { onset.plus(it.toLong()) }
            .let { days -> days.take(days.indexOf(cease) + 1) }
            .toSet()
    }

    fun firstDayOfWeek(locale: Locale, device: Locale = deviceLocale()): DayOfWeek =
        weekData(locale, device)?.let { dayOf(it.firstDayOfWeek) } ?: DEFAULT_FIRST_DAY

    /** [locale] itself when it names a region, else [locale] with the [device] region, else null. */
    fun withRegion(locale: Locale, device: Locale): Locale? = when {
        locale.country.isNotEmpty() -> locale
        device.country.isNotEmpty() -> Locale.Builder().setLocale(locale).setRegion(device.country).build()
        else -> null
    }

    /** The system language, not the per-app one (`Locale.getDefault()` follows the app on 13+). */
    fun deviceLocale(): Locale = Resources.getSystem().configuration.locales[0] ?: Locale.getDefault()

    private fun weekData(locale: Locale, device: Locale): Calendar.WeekData? {
        val regional = withRegion(locale, device) ?: return null
        return runCatching { Calendar.getInstance(ULocale.forLocale(regional)).weekData }.getOrNull()
    }

    /** ICU numbers days 1 (Sunday) to 7 (Saturday). */
    private fun dayOf(icuDay: Int): DayOfWeek = DayOfWeek.SUNDAY.plus((icuDay - Calendar.SUNDAY).toLong())
}
