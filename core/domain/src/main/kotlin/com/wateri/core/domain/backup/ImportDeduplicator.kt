package com.wateri.core.domain.backup

import com.wateri.core.model.drink.DrinkLog
import java.time.temporal.ChronoUnit
import kotlin.math.roundToLong

/**
 * Drops imported rows that are already in the history. Two logs match when they fall in the same minute, have the
 * same drink type and the same raw volume (to 0.1 ml). Matching is one-to-one, so two identical drinks in the same
 * minute are kept twice on a first import and skipped twice on a re-import. Archived history rows never match.
 */
object ImportDeduplicator {
    data class Split(val fresh: List<DrinkLog>, val duplicates: Int)

    fun split(existing: List<DrinkLog>, incoming: List<DrinkLog>): Split {
        val available = existing.filterNot { it.isArchived }.groupingBy(::keyOf).eachCount().toMutableMap()
        val fresh = mutableListOf<DrinkLog>()
        var duplicates = 0
        incoming.forEach { log ->
            val key = keyOf(log)
            val left = available[key] ?: 0
            if (left > 0) {
                available[key] = left - 1
                duplicates++
            } else {
                fresh += log
            }
        }
        return Split(fresh, duplicates)
    }

    private data class Key(val minute: Long, val drinkTypeId: Long, val decilitres: Long)

    private fun keyOf(log: DrinkLog) = Key(
        minute = log.loggedAt.truncatedTo(ChronoUnit.MINUTES).epochSecond,
        drinkTypeId = log.drinkTypeId,
        decilitres = (log.volume.value * 10).roundToLong(),
    )
}
