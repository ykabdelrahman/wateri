package com.wateri.core.domain.usecase

import com.wateri.core.domain.backup.CsvExporter
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Full drink history as CSV text; the caller writes it to a user-chosen file (SAF). */
class ExportCsvUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val drinkTypes: DrinkTypeRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(): String {
        val names = drinkTypes.observeAll().first().associate { it.id to it.name }
        val all = logs.observeLogsBetween(Instant.EPOCH, EvaluateAchievementsUseCase.ALL_TIME_END).first()
        return CsvExporter.export(all, names, clock.zone)
    }
}
