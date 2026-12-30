package com.wateri.feature.settings.general

import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.common.format.WeightFormatter
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import java.util.Locale

/** What the user's own numbers look like in each unit, shown next to every unit option. */
internal object UnitPreview {
    fun volumes(goal: Milliliters, locale: Locale = Locale.getDefault()): List<Pair<VolumeUnit, String>> =
        VOLUME_ORDER.map { it to VolumeFormatter.format(goal, it, locale) }

    fun weights(weightKg: Double, locale: Locale = Locale.getDefault()): List<Pair<WeightUnit, String>> =
        WeightUnit.entries.map { it to WeightFormatter.format(weightKg, it, locale) }

    /** Order of the original's Units screen. */
    val VOLUME_ORDER = listOf(VolumeUnit.ML, VolumeUnit.L, VolumeUnit.US_OZ, VolumeUnit.UK_OZ)
}
