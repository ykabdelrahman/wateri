package com.wateri.feature.history

import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.unit.Milliliters
import java.time.ZoneId

/** [DrinkLog] → list row. The drink type's name wins over the cup name ("Smoothie", not "Large cup"). */
internal object LogItems {
    fun of(log: DrinkLog, types: Map<Long, DrinkType>, dayGoal: Milliliters, zone: ZoneId): LogItem = LogItem(
        id = log.id,
        name = types[log.drinkTypeId]?.name ?: log.cupName,
        icon = log.cupIcon,
        colorHex = log.cupColorHex,
        volume = log.volume,
        time = log.loggedAt.atZone(zone).toLocalTime(),
        percentOfGoal = if (dayGoal.value > 0.0) log.hydrated / dayGoal else 0.0,
        hydrated = log.hydrated,
    )
}
