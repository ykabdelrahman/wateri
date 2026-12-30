package com.wateri.core.common.format

import java.util.Locale
import kotlin.math.roundToInt

/** Progress fraction (0.0..n) -> "45%". Values above 1 are kept (overachieving shows "120%"). */
object PercentFormatter {
    fun format(fraction: Double, locale: Locale = Locale.getDefault()): String {
        val percent = (fraction.coerceAtLeast(0.0) * 100).roundToInt()
        return "${decimalFormat(locale, maxFractionDigits = 0).format(percent)}%"
    }

    /**
     * [format] wrapped in a left-to-right isolate (LRI … PDI), for a percent embedded in a longer sentence:
     * inside an Arabic paragraph the bare "13%" otherwise reorders to "%13".
     */
    fun formatIsolated(fraction: Double, locale: Locale = Locale.getDefault()): String =
        "$LRI${format(fraction, locale)}$PDI"

    private const val LRI = '\u2066'
    private const val PDI = '\u2069'
}
