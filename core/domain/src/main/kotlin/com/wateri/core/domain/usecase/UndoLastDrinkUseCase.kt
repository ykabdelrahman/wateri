package com.wateri.core.domain.usecase

import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.drink.DrinkLog
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Archives (soft-deletes) today's newest log, e.g. for shake-to-undo. Returns it, or null if today is empty. */
class UndoLastDrinkUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val profiles: ProfileRepository,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) {
    suspend operator fun invoke(): DrinkLog? {
        val today = DayWindow.dayOf(clock.instant(), profiles.get().dayStartAt, clock.zone)
        val last = logs.observeLogsForDay(today).first()
            .filterNot { it.isArchived }
            .maxWithOrNull(compareBy<DrinkLog> { it.loggedAt }.thenBy { it.id })
            ?: return null
        logs.archive(last.id)
        scheduler.rescheduleAll()
        return last
    }
}
