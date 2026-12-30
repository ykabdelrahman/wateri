package com.wateri.core.domain.backup

import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Result of [CsvImporter.parse]; [skippedLines] are 1-based record numbers that could not be read. */
data class CsvParseResult(val logs: List<DrinkLog>, val skippedLines: List<Int>)

/**
 * Reads the [CsvExporter] format back into new (id 0) logs with source IMPORT. Drinks are matched by name
 * (unknown → Water); the factor is hydrated ÷ volume when present, else the drink type's factor. The optional
 * `goal_ml` column (absent in older exports) fills `goalAtLog`.
 */
object CsvImporter {
    fun parse(text: String, drinkTypes: List<DrinkType>, zone: ZoneId): CsvParseResult {
        val records = CsvFormat.parse(text.removePrefix("﻿"))
        val logs = mutableListOf<DrinkLog>()
        val skipped = mutableListOf<Int>()
        records.forEachIndexed { index, fields ->
            if (index == 0 && fields.firstOrNull()?.trim().equals("date", ignoreCase = true)) return@forEachIndexed
            val log = runCatching { toLog(fields, drinkTypes, zone) }.getOrNull()
            if (log != null) logs += log else skipped += index + 1
        }
        return CsvParseResult(logs, skipped)
    }

    private fun toLog(fields: List<String>, drinkTypes: List<DrinkType>, zone: ZoneId): DrinkLog? {
        if (fields.size < 4) return null
        val date = LocalDate.parse(fields[0].trim())
        val time = LocalTime.parse(fields[1].trim())
        val drinkName = fields[2].trim()
        val volume = fields[3].trim().toDouble().takeIf { it > 0.0 && it.isFinite() } ?: return null
        val type = drinkTypes.firstOrNull { it.name.equals(drinkName, ignoreCase = true) }
            ?: drinkTypes.firstOrNull { it.id == DrinkCatalog.WATER_ID }
            ?: DrinkCatalog.byId(DrinkCatalog.WATER_ID)!!
        val hydrated = fields.getOrNull(4)?.trim()?.toDoubleOrNull()
        val factor = hydrated?.let { (it / volume).coerceIn(HydrationFactor.RANGE) }?.let(::HydrationFactor)
            ?: type.hydrationFactor
        val cupName = fields.getOrNull(5)?.trim().orEmpty().ifEmpty { type.name }
        val goal = fields.getOrNull(6)?.trim()?.toDoubleOrNull()?.takeIf { it > 0.0 && it.isFinite() }
        return DrinkLog(
            id = 0,
            loggedAt = date.atTime(time).atZone(zone).toInstant(),
            volume = Milliliters(volume),
            hydrated = Milliliters(volume * factor.value),
            drinkTypeId = type.id,
            cupName = cupName,
            cupIcon = type.icon,
            cupColorHex = type.colorHex,
            hydrationFactor = factor,
            source = DrinkLogSource.IMPORT,
            goalAtLog = goal?.let(::Milliliters),
        )
    }
}
