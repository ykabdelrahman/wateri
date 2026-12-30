package com.wateri.feature.settings.component

import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import kotlin.math.roundToInt

/**
 * The number pad types whole numbers, so volumes are entered in a unit where whole numbers are fine
 * enough: millilitres for ml and L users, ounces for the oz units (same rule as the log sheet).
 */
internal object VolumeEntry {
    fun padUnit(unit: VolumeUnit): VolumeUnit = if (unit == VolumeUnit.L) VolumeUnit.ML else unit

    fun maxDigits(padUnit: VolumeUnit): Int = if (padUnit == VolumeUnit.ML) 4 else 3

    fun digitsFor(volume: Milliliters, padUnit: VolumeUnit): String =
        volume.toUnit(padUnit).roundToInt().coerceAtLeast(0).toString().take(maxDigits(padUnit))

    fun toMilliliters(amount: Int, padUnit: VolumeUnit): Milliliters = Milliliters.of(amount.toDouble(), padUnit)
}
