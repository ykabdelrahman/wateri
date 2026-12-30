package com.wateri.core.common.format

import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import java.util.Locale

/** "2,700 ml", "2.7 L", "91.3 oz". Precision follows what each unit needs to stay readable. */
object VolumeFormatter {
    fun format(volume: Milliliters, unit: VolumeUnit, locale: Locale = Locale.getDefault()): String =
        "${formatNumber(volume, unit, locale)} ${UnitSymbols.of(unit, locale)}"

    /** The number only, e.g. for large headline text with a separate unit label. */
    fun formatNumber(volume: Milliliters, unit: VolumeUnit, locale: Locale = Locale.getDefault()): String =
        decimalFormat(locale, fractionDigits(unit)).format(volume.toUnit(unit))

    private fun fractionDigits(unit: VolumeUnit): Int = when (unit) {
        VolumeUnit.ML -> 0
        VolumeUnit.L -> 2
        VolumeUnit.US_OZ, VolumeUnit.UK_OZ -> 1
    }
}
