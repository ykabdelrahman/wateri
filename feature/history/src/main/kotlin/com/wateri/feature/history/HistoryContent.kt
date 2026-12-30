package com.wateri.feature.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.SectionHeader
import com.wateri.core.designsystem.component.SegmentedTabs
import com.wateri.core.designsystem.component.TabLayout
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.history.component.ChartCard
import com.wateri.feature.history.component.DrinkTypeCard
import com.wateri.feature.history.component.HistoryTopBar
import com.wateri.feature.history.component.LogsCard
import com.wateri.feature.history.component.PeriodNavigator
import com.wateri.feature.history.component.PeriodStatsRow

/** Every user intent on the History tab. */
@Immutable
data class HistoryActions(
    val onPeriod: (HistoryPeriod) -> Unit = {},
    val onPrevious: () -> Unit = {},
    val onNext: () -> Unit = {},
    val onShowCurrent: () -> Unit = {},
    val onFilter: (Long?) -> Unit = {},
    val onLogDrink: () -> Unit = {},
    val onEditLog: (Long) -> Unit = {},
    val onViewAllLogs: () -> Unit = {},
)

/** Stateless History tab: title bar + filter, D/W/M/Y tabs, period navigator, chart, logs or stats, donut. */
@Composable
fun HistoryContent(state: HistoryUiState, actions: HistoryActions, modifier: Modifier = Modifier) {
    val gutter = WateriTheme.spacing.screen
    val formats = rememberHistoryFormats(state.unit)
    val tabs = listOf(
        R.string.history_tab_day_full,
        R.string.history_tab_week_full,
        R.string.history_tab_month_full,
        R.string.history_tab_year_full,
    ).map { stringResource(it) }
    val period: @Composable () -> Unit = {
        PeriodNavigator(
            label = periodLabel(state, formats),
            isCurrent = state.isCurrentPeriod,
            onPrevious = actions.onPrevious,
            onNext = actions.onNext,
            onShowCurrent = actions.onShowCurrent,
            modifier = Modifier.padding(vertical = 4.dp),
        )
    }
    val details: @Composable () -> Unit = {
        if (state.period == HistoryPeriod.DAY) {
            DayLogsSection(state, formats, actions)
        } else {
            PeriodStatsRow(state.stats, formats, Modifier.padding(top = 12.dp))
        }
    }
    TabLayout(
        modifier,
        controls = { wide ->
            HistoryTopBar(
                options = state.filterOptions,
                selected = state.selectedFilter,
                onFilter = actions.onFilter,
                onLogDrink = actions.onLogDrink,
                modifier = Modifier.padding(start = gutter, end = gutter - 8.dp, top = 8.dp),
            )
            SegmentedTabs(
                options = tabs,
                selectedIndex = state.period.ordinal,
                onSelect = { actions.onPeriod(HistoryPeriod.entries[it]) },
                modifier = Modifier.padding(horizontal = gutter, vertical = 8.dp),
            )
            if (wide) {
                Column(Modifier.padding(horizontal = gutter)) {
                    period()
                    if (!state.isLoading) details()
                }
            }
        },
    ) { wide ->
        val listState = rememberLazyListState()
        LaunchedEffect(state.period) { listState.scrollToItem(0) }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = gutter,
                end = gutter,
                top = if (wide) 12.dp else 0.dp,
                bottom = 32.dp,
            ),
        ) {
            if (!wide) item(key = "navigator") { period() }
            // The title, tabs and "Today" are already true; an empty chart or "no logs" would be a guess.
            if (state.isLoading) return@LazyColumn
            item(key = "chart") { ChartCard(state, formats, actions.onLogDrink) }
            if (state.chart.isEmpty && state.filter != null) {
                item(key = "reset") {
                    SecondaryButton(
                        stringResource(R.string.history_clear_filter),
                        onClick = { actions.onFilter(null) },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    )
                }
            }
            if (!wide) item(key = "details") { details() }
            if (state.slices.isNotEmpty() && state.filter == null) {
                item(key = "types") {
                    Column {
                        SectionHeader(stringResource(R.string.history_drink_type))
                        DrinkTypeCard(state.slices, formats, animationKey = Pair(state.period, state.from))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayLogsSection(state: HistoryUiState, formats: HistoryFormats, actions: HistoryActions) {
    val isToday = state.from == state.today
    if (state.logs.isEmpty()) {
        // Logging is offered inside the empty chart card; this only leads to earlier days.
        SecondaryButton(
            stringResource(R.string.history_all_logs),
            actions.onViewAllLogs,
            Modifier.fillMaxWidth().padding(top = 12.dp),
            quiet = true,
        )
        return
    }
    Column {
        SectionHeader(
            title = stringResource(if (isToday) R.string.history_todays_logs else R.string.history_days_logs),
            action = stringResource(R.string.history_view_all),
            onAction = actions.onViewAllLogs,
        )
        LogsCard(
            logs = state.logs,
            formats = formats,
            onEditLog = actions.onEditLog,
            explainFactors = true,
        )
    }
}
