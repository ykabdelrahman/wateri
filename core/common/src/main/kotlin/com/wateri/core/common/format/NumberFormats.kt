package com.wateri.core.common.format

import java.text.NumberFormat
import java.util.Locale

/** Grouped decimal formatter with 0..[maxFractionDigits] fraction digits (trailing zeros dropped). */
internal fun decimalFormat(locale: Locale, maxFractionDigits: Int): NumberFormat =
    NumberFormat.getNumberInstance(locale).apply {
        isGroupingUsed = true
        minimumFractionDigits = 0
        maximumFractionDigits = maxFractionDigits
    }
