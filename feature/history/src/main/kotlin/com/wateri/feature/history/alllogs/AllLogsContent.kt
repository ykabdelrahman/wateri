package com.wateri.feature.history.alllogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.designsystem.component.CircleAction
import com.wateri.core.designsystem.component.EmptyState
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.history.HistoryFormats
import com.wateri.feature.history.R
import com.wateri.feature.history.component.LogsCard
import com.wateri.feature.history.dayLabel
import com.wateri.feature.history.rememberHistoryFormats

/** "All logs": every entry grouped by app day (newest first); tap an entry to edit it. */
@Composable
fun AllLogsContent(
    state: AllLogsUiState,
    onBack: () -> Unit,
    onEditLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    val formats = rememberHistoryFormats(state.unit)
    Column(
        modifier.fillMaxSize().background(colors.background).systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            AllLogsTopBar(onBack)
            when {
                // Just the title until the logs are read: "no logs" would be a guess.
                state.isLoading -> Unit

                state.days.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = stringResource(R.string.history_no_logs_title),
                        message = stringResource(R.string.history_no_logs_all),
                    )
                }

                else -> LazyColumn(
                    contentPadding = PaddingValues(
                        start = WateriTheme.spacing.screen,
                        end = WateriTheme.spacing.screen,
                        bottom = 32.dp,
                    ),
                ) {
                    items(state.days, key = {
                        it.date.toEpochDay()
                    }) { day -> DaySection(day, state, formats, onEditLog) }
                }
            }
        }
    }
}

@Composable
private fun DaySection(day: LogDay, state: AllLogsUiState, formats: HistoryFormats, onEditLog: (Long) -> Unit) {
    val colors = WateriTheme.colors
    val title = if (day.date == state.today || day.date == state.today.minusDays(1)) {
        dayLabel(day.date, state.today, formats)
    } else {
        day.date.format(formats.fullDay)
    }
    val percent = PercentFormatter.format(if (day.goal.value > 0.0) day.total / day.goal else 0.0, formats.locale)
    Column {
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                style = WateriTheme.typography.titleSmall,
                color = colors.text,
                modifier = Modifier.padding(end = 12.dp).semantics { heading() },
            )
            Text(
                stringResource(R.string.history_day_total, formats.volume(day.total), percent),
                style = WateriTheme.typography.labelSmall,
                color = colors.primary,
            )
        }
        val level = if (day.goal.value > 0.0) (day.total / day.goal).toFloat() else 0f
        Box(
            Modifier.fillMaxWidth().padding(bottom = 10.dp).height(5.dp)
                .clip(WateriTheme.shapes.pill).background(colors.track),
        ) {
            Box(
                Modifier.fillMaxWidth(level.coerceIn(0f, 1f)).height(5.dp).background(
                    if (level >=
                        1f
                    ) {
                        colors.success
                    } else {
                        colors.primary
                    },
                ),
            )
        }
        LogsCard(day.logs, formats, onEditLog = onEditLog)
    }
}

@Composable
private fun AllLogsTopBar(onBack: () -> Unit) {
    val colors = WateriTheme.colors
    val back = stringResource(R.string.history_back)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleAction(WateriIcons.Ui.back, back, onBack)
        Text(
            stringResource(R.string.history_all_logs),
            style = WateriTheme.typography.title,
            color = colors.text,
            modifier = Modifier.padding(start = 12.dp).semantics { heading() },
        )
    }
}
