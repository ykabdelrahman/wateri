package com.wateri.core.domain.backup

import com.wateri.core.model.drink.DrinkLog
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Drink history as CSV: `date,time,drink,volume_ml,hydrated_ml,cup,goal_ml` (goal empty when not recorded),
 * oldest first, archived rows skipped.
 */
object CsvExporter {
    private val DATE = DateTimeFormatter.ISO_LOCAL_DATE
    private val TIME = DateTimeFormatter.ofPattern("HH:mm")

    fun export(logs: List<DrinkLog>, drinkNames: Map<Long, String>, zone: ZoneId): String = buildString {
        appendLine(CsvFormat.HEADER.joinToString(","))
        logs.filterNot { it.isArchived }.sortedBy { it.loggedAt }.forEach { log ->
            val local = log.loggedAt.atZone(zone)
            val row = listOf(
                DATE.format(local),
                TIME.format(local),
                drinkNames[log.drinkTypeId] ?: log.cupName,
                CsvFormat.number(log.volume.value),
                CsvFormat.number(log.hydrated.value),
                log.cupName,
                log.goalAtLog?.let { CsvFormat.number(it.value) }.orEmpty(),
            )
            appendLine(row.joinToString(",") { CsvFormat.escape(it) })
        }
    }
}
