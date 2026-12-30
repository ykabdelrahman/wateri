package com.wateri.core.domain.usecase

import com.wateri.core.domain.backup.CsvImporter
import com.wateri.core.domain.backup.ImportDeduplicator
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.model.drink.DrinkLog
import java.time.Clock
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Outcome of a CSV import: rows added, rows already in the history, and rows that could not be read. */
data class CsvImportResult(val imported: Int, val skippedDuplicates: Int, val invalidRows: Int)

/**
 * Adds the rows of a CSV export to the history, skipping rows already there (`ImportDeduplicator`), so importing
 * the same file twice changes nothing. Achievements are evaluated and reminders re-planned once, after the import.
 */
class ImportCsvUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val drinkTypes: DrinkTypeRepository,
    private val evaluateAchievements: EvaluateAchievementsUseCase,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) {
    suspend operator fun invoke(csv: String): CsvImportResult {
        val parsed = CsvImporter.parse(csv, drinkTypes.observeAll().first(), clock.zone)
        val existing = if (parsed.logs.isEmpty()) emptyList() else history(parsed.logs.minOf { it.loggedAt })
        val split = ImportDeduplicator.split(existing, parsed.logs)
        if (split.fresh.isNotEmpty()) {
            split.fresh.forEach { logs.insert(it) }
            evaluateAchievements()
            scheduler.rescheduleAll()
        }
        return CsvImportResult(split.fresh.size, split.duplicates, parsed.skippedLines.size)
    }

    /** Non-archived history from the minute of the earliest imported row onwards. */
    private suspend fun history(from: Instant): List<DrinkLog> = logs
        .observeLogsBetween(from.truncatedTo(ChronoUnit.MINUTES), EvaluateAchievementsUseCase.ALL_TIME_END)
        .first()
}
