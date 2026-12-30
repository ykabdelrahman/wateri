package com.wateri.feature.history

import com.wateri.core.domain.time.DayWindow
import com.wateri.core.domain.usecase.DaySummary
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

/** Builds [HistoryChart]s from (already filtered) days. Pure; see [HistoryMapper]. */
internal object ChartBuilder {
    private const val HOURS = 24

    /** 24 hourly bars from the app day's start, plus the running total up to [now] (whole day when past). */
    fun day(day: DaySummary, logs: List<DrinkLog>, dayStartAt: LocalTime, zone: ZoneId, now: Instant): HistoryChart {
        val start = DayWindow.startOf(day.date, dayStartAt, zone)
        val perHour = DoubleArray(HOURS)
        logs.forEach { log ->
            val hour = Duration.between(start, log.loggedAt).toHours().toInt().coerceIn(0, HOURS - 1)
            perHour[hour] += log.hydrated.value
        }
        val elapsedHours = Duration.between(start, now).toHours().coerceIn(-1, HOURS.toLong() - 1).toInt()
        val points = (0 until HOURS).map { index ->
            ChartPoint(
                index = index,
                value = Milliliters(perHour[index]),
                hour = (dayStartAt.hour + index) % HOURS,
                isFuture = index > elapsedHours,
            )
        }
        var sum = 0.0
        val running = (0..elapsedHours).map { index ->
            sum += perHour[index]
            Milliliters(sum)
        }
        return HistoryChart(points, day.goal, running)
    }

    /** One bar per day (Week, Month). */
    fun days(days: List<FilteredDay>, goal: Milliliters, today: LocalDate): HistoryChart = HistoryChart(
        points = days.mapIndexed { index, day ->
            ChartPoint(
                index = index,
                value = day.total,
                date = day.date,
                isFuture = day.date.isAfter(today),
                isGoalReached = day.isGoalReached,
            )
        },
        goal = goal,
    )

    /**
     * One bar per month holding its daily average over the days that count ([isCounted]: from [start], not in the
     * future) (Year). Months before [start] or after today have no bar.
     */
    fun months(days: List<FilteredDay>, goal: Milliliters, today: LocalDate, start: LocalDate? = null): HistoryChart {
        val byMonth = days.groupBy { YearMonth.from(it.date) }
        val points = byMonth.entries.sortedBy { it.key }.mapIndexed { index, (month, monthDays) ->
            val elapsed = monthDays.filter { it.date.isCounted(start, today) }
            val total = elapsed.fold(Milliliters.ZERO) { sum, day -> sum + day.total }
            ChartPoint(
                index = index,
                value = if (elapsed.isEmpty()) Milliliters.ZERO else Milliliters(total.value / elapsed.size),
                date = month.atDay(1),
                isFuture = monthDays.first().date.isAfter(today),
                isGoalReached = goal.value > 0.0 && elapsed.isNotEmpty() && total.value / elapsed.size >= goal.value,
            )
        }
        return HistoryChart(points, goal)
    }
}

/** A day of the range after the drink filter: [total] counts filtered logs; [isGoalReached] all drinks. */
internal data class FilteredDay(
    val date: LocalDate,
    val total: Milliliters,
    val logs: List<DrinkLog>,
    val isGoalReached: Boolean,
)
