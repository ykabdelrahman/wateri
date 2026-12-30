package com.wateri.feature.history

import com.wateri.core.domain.hydration.HydrationMath
import com.wateri.core.domain.usecase.HistorySummary
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Everything [HistoryMapper.map] needs besides the summary. */
internal data class HistoryInputs(
    val period: HistoryPeriod,
    val filter: Long?,
    val types: List<DrinkType>,
    val profile: Profile,
    val today: LocalDate,
    val now: Instant,
    val zone: ZoneId,
    /** App day of `AppSettings.firstUseAt`; null when unknown. */
    val firstUseDay: LocalDate? = null,
)

/** Pure [HistorySummary] → [HistoryUiState]: applies the drink filter, builds the chart, stats, donut and rows. */
internal object HistoryMapper {
    /** Donut shows this many types; the rest folds into "Other". */
    const val MAX_SLICES = 5

    fun map(summary: HistorySummary, inputs: HistoryInputs): HistoryUiState {
        val (period, filter, types, profile, today) = inputs
        val typesById = types.associateBy { it.id }
        val days = summary.days.map { day ->
            val logs = if (filter == null) day.logs else day.logs.filter { it.drinkTypeId == filter }
            FilteredDay(day.date, HydrationMath.total(logs), logs, day.isGoalReached)
        }
        // Averages and "goal met" count only days the app was in use: not before tracking began, not in the future.
        val start = trackingStart(inputs.firstUseDay, summary)
        val elapsed = days.filter { it.date.isCounted(start, today) }
        val total = days.fold(Milliliters.ZERO) { sum, day -> sum + day.total }
        val chart = when (period) {
            HistoryPeriod.DAY ->
                ChartBuilder.day(summary.days.first(), days.first().logs, profile.dayStartAt, inputs.zone, inputs.now)

            HistoryPeriod.WEEK, HistoryPeriod.MONTH -> ChartBuilder.days(days, profile.goal, today)

            HistoryPeriod.YEAR -> ChartBuilder.months(days, profile.goal, today, start)
        }
        val dayGoal = summary.days.first().goal
        return HistoryUiState(
            isLoading = false,
            period = period,
            from = summary.range.from,
            to = summary.range.to,
            today = today,
            unit = profile.volumeUnit,
            goal = profile.goal,
            filter = filter,
            filterOptions = types.filter { it.isActive }.map { FilterOption(it.id, it.name, it.icon, it.colorHex) },
            chart = chart,
            stats = PeriodStats(
                total = total,
                average = if (elapsed.isEmpty()) Milliliters.ZERO else Milliliters(total.value / elapsed.size),
                dayGoal = if (period == HistoryPeriod.DAY) dayGoal else profile.goal,
                goalDays = elapsed.count { it.isGoalReached },
                elapsedDays = elapsed.size,
                bestStreak = bestStreak(elapsed.map { it.isGoalReached }),
            ),
            slices = slices(summary, typesById),
            logs = if (period == HistoryPeriod.DAY) {
                days.first().logs.sortedByDescending { it.loggedAt }
                    .map { LogItems.of(it, typesById, dayGoal, inputs.zone) }
            } else {
                emptyList()
            },
        )
    }

    /**
     * First day that counts toward averages: the earlier of the first-use day and the oldest log in the range (so
     * imported history before first use still counts). Null when neither is known: then every past day counts.
     */
    fun trackingStart(firstUseDay: LocalDate?, summary: HistorySummary): LocalDate? {
        val oldestLogDay = summary.days.firstOrNull { it.logs.isNotEmpty() }?.date
        return listOfNotNull(firstUseDay, oldestLogDay).minOrNull()
    }

    /** Longest run of consecutive goal days. */
    fun bestStreak(goalReached: List<Boolean>): Int {
        var best = 0
        var run = 0
        goalReached.forEach { reached ->
            run = if (reached) run + 1 else 0
            best = maxOf(best, run)
        }
        return best
    }

    /** Largest drink types first; beyond [MAX_SLICES] the tail folds into one "Other" slice (typeId null). */
    fun slices(summary: HistorySummary, types: Map<Long, DrinkType>): List<DrinkSlice> {
        val total = summary.byDrinkType.values.sumOf { it.value }
        if (total <= 0.0) return emptyList()
        val sorted = summary.byDrinkType.entries.filter { it.value.value > 0.0 }.sortedByDescending { it.value }
        val keep = if (sorted.size > MAX_SLICES) sorted.take(MAX_SLICES - 1) else sorted
        val slices = keep.map { (id, amount) ->
            val type = types[id]
            val fallback = summary.logs.firstOrNull { it.drinkTypeId == id }
            DrinkSlice(
                typeId = id,
                name = type?.name ?: fallback?.cupName.orEmpty(),
                colorHex = type?.colorHex ?: fallback?.cupColorHex ?: "#3498db",
                amount = amount,
                fraction = (amount.value / total).toFloat(),
            )
        }
        val rest = sorted.drop(keep.size).fold(Milliliters.ZERO) { sum, entry -> sum + entry.value }
        return if (rest.value > 0.0) {
            slices + DrinkSlice(null, "", OTHER_COLOR, rest, (rest.value / total).toFloat())
        } else {
            slices
        }
    }

    /** "Other" is drawn in the UI's neutral; this hex is only a placeholder for previews/tests. */
    const val OTHER_COLOR = "#8e9196"
}

/** A day that counts toward averages: on or after [start] (when known) and not after [today]. */
internal fun LocalDate.isCounted(start: LocalDate?, today: LocalDate): Boolean =
    !isAfter(today) && (start == null || !isBefore(start))
