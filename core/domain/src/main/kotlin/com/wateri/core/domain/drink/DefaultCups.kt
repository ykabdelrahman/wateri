package com.wateri.core.domain.drink

import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.Milliliters

/** The four seeded "My Cups", as in the recording: Water 250 ml, Tea 180 ml, Smoothie 420 ml, Water 500 ml. */
object DefaultCups {
    val all: List<Cup> by lazy {
        listOf(
            cupOf(id = 1, name = "Water", volumeMl = 250.0, drinkTypeId = DrinkCatalog.WATER_ID),
            cupOf(id = 2, name = "Tea", volumeMl = 180.0, drinkTypeId = DrinkCatalog.TEA_ID),
            cupOf(id = 3, name = "Smoothie", volumeMl = 420.0, drinkTypeId = DrinkCatalog.SMOOTHIE_ID),
            cupOf(id = 4, name = "Water", volumeMl = 500.0, drinkTypeId = DrinkCatalog.WATER_ID),
        )
    }

    val ids: Set<Long> by lazy { all.map { it.id }.toSet() }

    private fun cupOf(id: Long, name: String, volumeMl: Double, drinkTypeId: Long): Cup {
        val type = requireNotNull(DrinkCatalog.byId(drinkTypeId))
        return Cup(
            id = id,
            orderIndex = (id - 1).toInt(),
            name = name,
            volume = Milliliters(volumeMl),
            icon = type.icon,
            colorHex = type.colorHex,
            drinkTypeId = drinkTypeId,
            hydrationFactor = type.hydrationFactor,
        )
    }
}
