package com.wateri.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.history.alllogs.AllLogsContent
import com.wateri.feature.history.alllogs.AllLogsUiState
import com.wateri.feature.history.alllogs.LogDay
import java.time.LocalDate
import java.time.LocalTime

private val Today: LocalDate = LocalDate.of(2026, 10, 21)
private val Goal = Milliliters(2_700.0)

private val PreviewLogs = listOf(
    LogItem(3, "Smoothie", "smoothie", "#2ecc71", Milliliters(420.0), LocalTime.of(18, 45), 0.14),
    LogItem(2, "Coffee", "coffee", "#4a3426", Milliliters(250.0), LocalTime.of(13, 10), 0.08, Milliliters(225.0)),
    LogItem(1, "Water", "small_water", "#3498db", Milliliters(500.0), LocalTime.of(8, 5), 0.19),
)

private val PreviewSlices = listOf(
    DrinkSlice(1, "Water", "#3498db", Milliliters(9_800.0), 0.62f),
    DrinkSlice(2, "Coffee", "#4a3426", Milliliters(2_400.0), 0.15f),
    DrinkSlice(3, "Smoothie", "#2ecc71", Milliliters(1_900.0), 0.12f),
    DrinkSlice(null, "", HistoryMapper.OTHER_COLOR, Milliliters(1_700.0), 0.11f),
)

private val DayState = HistoryUiState(
    isLoading = false,
    period = HistoryPeriod.DAY,
    from = Today,
    to = Today,
    today = Today,
    goal = Goal,
    chart = HistoryChart(
        points = (0 until 24).map { hour ->
            val value = mapOf(8 to 500.0, 13 to 250.0, 18 to 420.0)[hour] ?: 0.0
            ChartPoint(hour, Milliliters(value), hour = hour, isFuture = hour > 18)
        },
        goal = Goal,
        runningTotal = (0..18).map { hour ->
            Milliliters(listOf(8 to 500.0, 13 to 250.0, 18 to 420.0).filter { it.first <= hour }.sumOf { it.second })
        },
    ),
    stats = PeriodStats(total = Milliliters(1_170.0), dayGoal = Goal, elapsedDays = 1),
    slices = PreviewSlices.take(3),
    logs = PreviewLogs,
)

private val WeekState = DayState.copy(
    period = HistoryPeriod.WEEK,
    from = Today.minusDays(3),
    to = Today.plusDays(3),
    chart = HistoryChart(
        points = listOf(2_850.0, 2_100.0, 3_050.0, 1_170.0, 0.0, 0.0, 0.0).mapIndexed { index, value ->
            ChartPoint(index, Milliliters(value), date = Today.minusDays(3L - index), isFuture = index > 3)
        },
        goal = Goal,
    ),
    stats = PeriodStats(
        Milliliters(9_170.0),
        Milliliters(2_292.0),
        Goal,
        goalDays = 2,
        elapsedDays = 4,
        bestStreak = 1,
    ),
    slices = PreviewSlices,
    logs = emptyList(),
)

@ThemePreviews
@Composable
private fun HistoryDayPreview() = WateriTheme { HistoryContent(DayState, HistoryActions()) }

@ThemePreviews
@Composable
private fun HistoryWeekPreview() = WateriTheme { HistoryContent(WeekState, HistoryActions()) }

@Preview(name = "Empty day", widthDp = 360)
@Composable
private fun HistoryEmptyDayPreview() = WateriTheme {
    HistoryContent(
        DayState.copy(
            chart = HistoryChart(DayState.chart.points.map { it.copy(value = Milliliters.ZERO) }, Goal),
            stats = PeriodStats(dayGoal = Goal, elapsedDays = 1),
            slices = emptyList(),
            logs = emptyList(),
        ),
        HistoryActions(),
    )
}

@ThemePreviews
@Composable
private fun AllLogsPreview() = WateriTheme {
    AllLogsContent(
        AllLogsUiState(
            isLoading = false,
            today = Today,
            days = listOf(
                LogDay(Today, Milliliters(1_170.0), Goal, PreviewLogs),
                LogDay(Today.minusDays(2), Milliliters(500.0), Goal, PreviewLogs.takeLast(1)),
            ),
        ),
        onBack = {},
        onEditLog = {},
    )
}
