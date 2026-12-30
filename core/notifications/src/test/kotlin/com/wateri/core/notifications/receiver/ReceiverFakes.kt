package com.wateri.core.notifications.receiver

import com.wateri.core.domain.reminder.QuickLogHandler
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLogSource
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

class CountingScheduler : ReminderScheduler {
    val rescheduled = AtomicInteger()

    override suspend fun rescheduleAll() {
        rescheduled.incrementAndGet()
    }

    override suspend fun cancelAll() = Unit
}

/** Each quick log becomes a "row" (cup id + source), the way the real handler inserts one drink log. */
class RecordingQuickLog : QuickLogHandler {
    val rows = CopyOnWriteArrayList<Pair<Long, DrinkLogSource>>()

    override suspend fun logCup(cupId: Long, source: DrinkLogSource): Set<AchievementId> {
        rows += cupId to source
        return emptySet()
    }
}
