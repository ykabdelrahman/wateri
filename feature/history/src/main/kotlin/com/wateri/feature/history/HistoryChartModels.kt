package com.wateri.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.history.chart.BarChartModel
import com.wateri.feature.history.chart.ChartScale
import java.time.YearMonth

/** The bar chart's data in the display unit, its axis and labels for the shown period. */
@Composable
internal fun barChartModel(state: HistoryUiState, formats: HistoryFormats): BarChartModel {
    val chart = state.chart
    val unit = state.unit
    val scale = ChartScale.nice(chart.max.toUnit(unit) * HEADROOM, fallback = Milliliters(1_000.0).toUnit(unit))
    val goalLabel = stringResource(R.string.history_goal, formats.volume(chart.goal))
    val points = chart.points
    val labels: List<String?> = points.map { point ->
        when (state.period) {
            HistoryPeriod.DAY -> point.hour?.takeIf { it % 6 == 0 }?.let(formats::hour)
            HistoryPeriod.WEEK -> point.date?.format(formats.weekday)
            HistoryPeriod.MONTH -> point.date?.takeIf { (it.dayOfMonth - 1) % 7 == 0 }?.format(formats.dayOnly)
            HistoryPeriod.YEAR -> point.date?.format(formats.narrowMonth)
        }
    }
    val tooltips = points.map { point ->
        val value = formats.volume(point.value)
        when (state.period) {
            HistoryPeriod.DAY -> "${point.hour?.let(formats::hour)} · $value"
            HistoryPeriod.WEEK, HistoryPeriod.MONTH -> "${point.date?.format(formats.weekdayDay)} · $value"
            HistoryPeriod.YEAR -> "${point.date?.format(formats.month)} · $value"
        }
    }
    val emphasis = when (state.period) {
        HistoryPeriod.DAY -> null
        HistoryPeriod.YEAR -> points.indexOfFirst { it.date?.let(YearMonth::from) == YearMonth.from(state.today) }
        else -> points.indexOfFirst { it.date == state.today }
    }.takeIf { it != null && it >= 0 }
    return BarChartModel(
        values = points.map { it.value.toUnit(unit) },
        labels = labels,
        tooltips = tooltips,
        scale = scale,
        tickLabels = scale.ticks.map { formats.number(Milliliters.of(it, unit)) },
        goal = chart.goal.toUnit(unit),
        goalLabel = goalLabel,
        line = chart.runningTotal.map { it.toUnit(unit) },
        future = points.map { it.isFuture },
        emphasis = emphasis,
    )
}

/** What the chart says, for screen readers. */
@Composable
internal fun chartDescription(state: HistoryUiState, formats: HistoryFormats): String {
    val stats = state.stats
    val label = periodLabel(state, formats)
    if (state.period == HistoryPeriod.DAY) {
        val goal = formats.volume(stats.dayGoal)
        val peak = state.chart.points.maxByOrNull { it.value }?.takeIf { it.value.value > 0.0 }
            ?: return stringResource(R.string.history_chart_day_empty, label, goal)
        return stringResource(
            R.string.history_chart_day,
            label,
            formats.volume(stats.total),
            goal,
            peak.hour?.let(formats::hour).orEmpty(),
        )
    }
    return pluralStringResource(
        R.plurals.history_chart_period,
        stats.elapsedDays,
        label,
        formats.volume(stats.average),
        formats.volume(state.goal),
        stats.goalDays,
        stats.elapsedDays,
    )
}

/** Room above the tallest mark so the goal label and tooltips never sit on a column. */
private const val HEADROOM = 1.08
