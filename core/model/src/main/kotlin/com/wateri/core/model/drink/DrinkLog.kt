package com.wateri.core.model.drink

import com.wateri.core.model.unit.Milliliters
import java.time.Instant

/**
 * One logged drink. Cup name/icon/colour are snapshotted so history survives cup edits.
 * [hydrated] = [volume] × [hydrationFactor] and is what counts toward the daily goal.
 * [goalAtLog] is the daily goal when the drink was logged (null for imported/legacy rows).
 */
data class DrinkLog(
    val id: Long,
    val loggedAt: Instant,
    val volume: Milliliters,
    val hydrated: Milliliters,
    val drinkTypeId: Long,
    val cupName: String,
    val cupIcon: String,
    val cupColorHex: String,
    val hydrationFactor: HydrationFactor,
    val source: DrinkLogSource,
    val notes: String? = null,
    val isArchived: Boolean = false,
    val goalAtLog: Milliliters? = null,
)
