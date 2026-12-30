package com.wateri.core.domain.hydration

import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.DrinkLog

/** One colour band of the water column, bottom-up. [colorHex] null = the theme's water colour. */
data class DrinkBand(val colorHex: String?, val fraction: Float)

/**
 * Splits a day's logs into stacked colour bands (shared by the home fill/ring and the widgets).
 * Fractions are shares of the water column and sum to 1; multiply by the clamped progress for ring arcs.
 * - no counted hydration → no bands;
 * - colour fill off → one water band;
 * - group by type → one band per drink type, in order of its first log, coloured like its latest log;
 * - otherwise → one band per log in time order, neighbours of the same colour merged.
 */
object DrinkBands {
    fun of(logs: List<DrinkLog>, settings: AppSettings): List<DrinkBand> =
        of(logs, colorFill = settings.colorFill, groupByType = settings.groupFillByType)

    fun of(logs: List<DrinkLog>, colorFill: Boolean, groupByType: Boolean): List<DrinkBand> {
        val counted = logs.filter { !it.isArchived && it.hydrated.value > 0.0 }.sortedBy { it.loggedAt }
        val total = counted.sumOf { it.hydrated.value }
        if (total <= 0.0) return emptyList()
        if (!colorFill) return listOf(DrinkBand(null, 1f))
        val groups: List<Pair<String, Double>> = if (groupByType) {
            counted.groupBy { it.drinkTypeId }.values.map { group ->
                group.last().cupColorHex to group.sumOf { it.hydrated.value }
            }
        } else {
            counted.fold(mutableListOf()) { acc, log ->
                val last = acc.lastOrNull()
                if (last != null && last.first.equals(log.cupColorHex, ignoreCase = true)) {
                    acc[acc.lastIndex] = last.first to last.second + log.hydrated.value
                } else {
                    acc += log.cupColorHex to log.hydrated.value
                }
                acc
            }
        }
        return groups.map { (hex, amount) -> DrinkBand(hex, (amount / total).toFloat()) }
    }
}
