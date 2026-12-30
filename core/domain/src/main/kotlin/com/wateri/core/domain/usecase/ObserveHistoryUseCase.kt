package com.wateri.core.domain.usecase

import com.wateri.core.domain.hydration.DayGoal
import com.wateri.core.domain.hydration.HydrationMath
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/** Per-day totals for a range; each day is measured against the goal recorded on its logs, else the current goal. */
class ObserveHistoryUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val profiles: ProfileRepository,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(range: HistoryRange): Flow<HistorySummary> = profiles.observe()
        .map { it.goal to it.dayStartAt }
        .distinctUntilChanged()
        .flatMapLatest { (goal, dayStartAt) ->
            val from = DayWindow.startOf(range.from, dayStartAt, clock.zone)
            val to = DayWindow.forDay(range.to, dayStartAt, clock.zone).endInclusive
            logs.observeLogsBetween(from, to).map { summarize(range, it, goal, dayStartAt) }
        }

    private fun summarize(
        range: HistoryRange,
        logs: List<DrinkLog>,
        goal: Milliliters,
        dayStartAt: LocalTime,
    ): HistorySummary {
        val zone = clock.zone
        val active = logs.filterNot { it.isArchived }.sortedBy { it.loggedAt }
        val byDay = active.groupBy { DayWindow.dayOf(it.loggedAt, dayStartAt, zone) }
        val days = range.days.map { date ->
            val dayLogs = byDay[date].orEmpty()
            val total = HydrationMath.total(dayLogs)
            val dayGoal = DayGoal.of(dayLogs, goal)
            DaySummary(date, total, dayGoal, HydrationMath.percent(total, dayGoal), dayLogs)
        }
        val total = HydrationMath.total(active)
        val today = DayWindow.dayOf(clock.instant(), dayStartAt, zone)
        val elapsedDays = range.days.count { !it.isAfter(today) }
        return HistorySummary(
            range = range,
            days = days,
            total = total,
            dailyAverage = if (elapsedDays == 0) Milliliters.ZERO else Milliliters(total.value / elapsedDays),
            goalDays = days.count { it.isGoalReached },
            byDrinkType = active.groupBy { it.drinkTypeId }.mapValues { HydrationMath.total(it.value) },
        )
    }

    /** Convenience for callers that only know a single date. */
    operator fun invoke(day: LocalDate): Flow<HistorySummary> = invoke(HistoryRange.day(day))
}
