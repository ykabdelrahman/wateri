package com.wateri.core.common.format

import com.wateri.core.model.unit.WeightUnit
import java.util.Locale

/** "70.2 kg" / "154.8 lb" from a weight stored in kilograms. */
object WeightFormatter {
    fun format(weightKg: Double, unit: WeightUnit, locale: Locale = Locale.getDefault()): String {
        val number = decimalFormat(locale, maxFractionDigits = 1).format(unit.fromKilograms(weightKg))
        return "$number ${UnitSymbols.of(unit, locale)}"
    }
}
