package com.wateri.feature.settings.cups

import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.component.VolumeEntry

/** Problems that keep a cup from being saved. */
enum class CupFormError { NAME_REQUIRED, AMOUNT_REQUIRED, AMOUNT_TOO_LARGE }

/** The cup being edited; [digits] is the amount as typed on the pad, in [VolumeEntry.padUnit]. */
data class CupForm(
    val name: String,
    val drinkTypeId: Long,
    val factor: Double,
    val digits: String,
    val icon: String,
    val colorHex: String,
) {
    fun volume(padUnit: VolumeUnit): Milliliters? =
        digits.toIntOrNull()?.takeIf { it > 0 }?.let { VolumeEntry.toMilliliters(it, padUnit) }

    fun errors(padUnit: VolumeUnit): Set<CupFormError> = buildSet {
        if (name.isBlank()) add(CupFormError.NAME_REQUIRED)
        val volume = volume(padUnit)
        when {
            volume == null -> add(CupFormError.AMOUNT_REQUIRED)
            volume.value > MAX_ML -> add(CupFormError.AMOUNT_TOO_LARGE)
        }
    }

    /**
     * Picking another drink type takes its hydration factor. Name, icon and colour follow the type too,
     * unless the user already changed them away from the previous type's values.
     */
    fun withType(previous: DrinkType?, next: DrinkType): CupForm = copy(
        drinkTypeId = next.id,
        factor = next.hydrationFactor.value,
        name = if (name.isBlank() || name == previous?.name) next.name else name,
        icon = if (previous == null || icon == previous.icon) next.icon else icon,
        colorHex = if (previous == null ||
            colorHex.equals(previous.colorHex, ignoreCase = true)
        ) {
            next.colorHex
        } else {
            colorHex
        },
    )

    fun toCup(id: Long, orderIndex: Int, padUnit: VolumeUnit): Cup = Cup(
        id = id,
        orderIndex = orderIndex,
        name = name.trim(),
        volume = requireNotNull(volume(padUnit)) { "Validate before saving" },
        icon = icon,
        colorHex = colorHex,
        drinkTypeId = drinkTypeId,
        hydrationFactor = HydrationFactor(factor.coerceIn(HydrationFactor.RANGE)).capped(),
    )

    companion object {
        /** Largest single cup: 5 L (a big jug), as in the log sheet's 4-digit ml pad. */
        const val MAX_ML = 5_000.0
        const val MAX_NAME = 24

        fun of(cup: Cup, padUnit: VolumeUnit) = CupForm(
            name = cup.name,
            drinkTypeId = cup.drinkTypeId,
            factor = cup.hydrationFactor.value,
            digits = VolumeEntry.digitsFor(cup.volume, padUnit),
            icon = cup.icon,
            colorHex = cup.colorHex,
        )

        /** A new cup starts as a 250 ml (or 8 oz) glass of [type]. */
        fun new(type: DrinkType, padUnit: VolumeUnit) = CupForm(
            name = type.name,
            drinkTypeId = type.id,
            factor = type.hydrationFactor.value,
            digits = if (padUnit == VolumeUnit.ML) "250" else "8",
            icon = type.icon,
            colorHex = type.colorHex,
        )
    }
}
