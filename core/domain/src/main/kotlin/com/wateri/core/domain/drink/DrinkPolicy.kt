package com.wateri.core.domain.drink

import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkType

/**
 * The December 2026 drink rules applied to rows from older data (a JSON backup); the v3 → v4 and v4 → v5 Room
 * migrations do the same in SQL. Logs are history and are never passed through here.
 * - Retired seeded types (anything with alcohol, [DrinkCatalog.RETIRED_IDS]) become inactive and archived; cups that use them are archived.
 * - Every factor above [HydrationFactor.MAX][com.wateri.core.model.drink.HydrationFactor.MAX] is capped.
 */
object DrinkPolicy {
    fun type(type: DrinkType): DrinkType {
        val capped = type.copy(hydrationFactor = type.hydrationFactor.capped())
        return if (DrinkCatalog.isRetired(capped)) capped.copy(isActive = false, isArchived = true) else capped
    }

    fun cup(cup: Cup): Cup = cup.copy(
        hydrationFactor = cup.hydrationFactor.capped(),
        isArchived = cup.isArchived || cup.drinkTypeId in DrinkCatalog.RETIRED_IDS,
    )
}
