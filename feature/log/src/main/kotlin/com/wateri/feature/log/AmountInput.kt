package com.wateri.feature.log

import com.wateri.core.designsystem.component.NumberPadKey
import com.wateri.core.designsystem.component.applyTo
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import kotlin.math.roundToInt

/**
 * The number pad types whole numbers only (1–9, 00, 0, ⌫), so amounts are entered in a unit where whole
 * numbers are fine-grained enough: millilitres for ml and L users, ounces for the oz units.
 */
object AmountInput {
    private const val MAX_ML_DIGITS = 4
    private const val MAX_OZ_DIGITS = 3

    fun padUnit(volumeUnit: VolumeUnit): VolumeUnit = if (volumeUnit == VolumeUnit.L) VolumeUnit.ML else volumeUnit

    fun maxDigits(padUnit: VolumeUnit): Int = if (padUnit == VolumeUnit.ML) MAX_ML_DIGITS else MAX_OZ_DIGITS

    /** The starting amount of a new log: a 250 ml glass, or 8 oz. */
    fun defaultDigits(padUnit: VolumeUnit): String = if (padUnit == VolumeUnit.ML) "250" else "8"

    fun applyKey(digits: String, key: NumberPadKey, padUnit: VolumeUnit): String =
        key.applyTo(digits, maxDigits(padUnit))

    /** Typed digits → volume; null when empty or zero (nothing to log). */
    fun toMilliliters(digits: String, padUnit: VolumeUnit): Milliliters? {
        val amount = digits.toIntOrNull()?.takeIf { it > 0 } ?: return null
        return Milliliters.of(amount.toDouble(), padUnit)
    }

    /** An existing volume as pad digits (rounded to the pad unit), e.g. for editing a log. */
    fun digitsFor(volume: Milliliters, padUnit: VolumeUnit): String =
        volume.toUnit(padUnit).roundToInt().coerceAtLeast(0).toString().take(maxDigits(padUnit))
}
