package com.wateri.core.domain.usecase

import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import java.time.Instant

/**
 * What to log. Name/icon/colour are snapshotted into the log. [loggedAt] = null means "now".
 * Build one with [fromCup] (My Cups, notification, widget) or [fromDrinkType] (Other Drinks numpad).
 */
data class LogDrinkRequest(
    val volume: Milliliters,
    val drinkTypeId: Long,
    val name: String,
    val icon: String,
    val colorHex: String,
    val hydrationFactor: HydrationFactor,
    val loggedAt: Instant? = null,
    val source: DrinkLogSource = DrinkLogSource.APP,
    val notes: String? = null,
) {
    companion object {
        fun fromCup(cup: Cup, loggedAt: Instant? = null, source: DrinkLogSource = DrinkLogSource.APP) = LogDrinkRequest(
            volume = cup.volume,
            drinkTypeId = cup.drinkTypeId,
            name = cup.name,
            icon = cup.icon,
            colorHex = cup.colorHex,
            hydrationFactor = cup.hydrationFactor,
            loggedAt = loggedAt,
            source = source,
        )

        fun fromDrinkType(
            type: DrinkType,
            volume: Milliliters,
            loggedAt: Instant? = null,
            source: DrinkLogSource = DrinkLogSource.APP,
        ) = LogDrinkRequest(
            volume = volume,
            drinkTypeId = type.id,
            name = type.name,
            icon = type.icon,
            colorHex = type.colorHex,
            hydrationFactor = type.hydrationFactor,
            loggedAt = loggedAt,
            source = source,
        )
    }
}
