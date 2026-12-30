package com.wateri.feature.history.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.HydrationRing
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.RingSegment
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.history.HistoryFormats
import com.wateri.feature.history.HistoryPeriod
import com.wateri.feature.history.HistoryUiState
import com.wateri.feature.history.R
import com.wateri.feature.history.barChartModel
import com.wateri.feature.history.chart.BarChart
import com.wateri.feature.history.chartDescription

@Composable
internal fun ChartCard(
    state: HistoryUiState,
    formats: HistoryFormats,
    onLogDrink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WateriCard(modifier.fillMaxWidth(), contentPadding = 18.dp) {
        ChartSummary(state, formats)
        if (state.chart.isEmpty) {
            EmptyChart(state, formats)
            if (state.period == HistoryPeriod.DAY && state.from == state.today && state.filter == null) {
                PillButton(
                    stringResource(R.string.history_log_drink),
                    onLogDrink,
                    Modifier.fillMaxWidth().padding(top = 14.dp),
                    leadingIcon = WateriIcons.Ui.add,
                )
            }
        } else {
            BarChart(
                model = barChartModel(state, formats),
                description = chartDescription(state, formats),
                animationKey = Triple(state.period, state.from, state.filter),
                modifier = Modifier.padding(top = 4.dp),
            )
            ChartLegend(state.period, Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun ChartSummary(state: HistoryUiState, formats: HistoryFormats) {
    val colors = WateriTheme.colors
    val stats = state.stats
    val isDay = state.period == HistoryPeriod.DAY
    val amount = if (isDay) stats.total else stats.average
    val target = if (isDay) stats.dayGoal else state.goal
    val fraction = if (target.value > 0.0) amount / target else 0.0
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(if (isDay) R.string.history_total else R.string.history_average),
                style = WateriTheme.typography.labelSmall,
                color = colors.textMuted,
            )
            Text(
                formats.volume(amount),
                style = WateriTheme.typography.numberLarge,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = 42.sp),
                color = colors.text,
            )
            Text(
                stringResource(R.string.history_goal, formats.volume(target)),
                style = WateriTheme.typography.bodySmall,
                color = colors.textMuted,
            )
        }
        HydrationRing(
            listOf(RingSegment(if (fraction >= 1) colors.success else colors.primary, fraction.toFloat())),
            modifier = Modifier.size(78.dp),
            strokeWidth = 7.dp,
        ) {
            Text(
                PercentFormatter.format(fraction, formats.locale),
                modifier = Modifier.padding(10.dp),
                style = WateriTheme.typography.numberMedium,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 19.sp),
                color = colors.text,
            )
        }
    }
}

@Composable
private fun EmptyChart(state: HistoryUiState, formats: HistoryFormats) {
    val description = chartDescription(state, formats)
    Column(
        Modifier.fillMaxWidth().padding(top = 18.dp).clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Lagoon(Modifier.fillMaxWidth().height(142.dp).clip(WateriTheme.shapes.medium)) {
            WaterFillCharacter(
                progress = 0f,
                layers = emptyList(),
                character = CharacterId("female2"),
                modifier = Modifier.align(Alignment.Center).width(146.dp),
            )
        }
        Text(
            stringResource(if (state.filter == null) R.string.history_no_logs_title else R.string.history_empty_filter),
            style = WateriTheme.typography.label,
            color = WateriTheme.colors.text,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ChartLegend(period: HistoryPeriod, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    // Keys wrap as whole items at large text, never mid-word.
    FlowRow(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (period == HistoryPeriod.DAY) {
            LegendKey(stringResource(R.string.history_per_hour)) { drawColumnKey(colors.water) }
            LegendKey(stringResource(R.string.history_running_total)) {
                drawLine(colors.primary, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 2.dp.toPx())
            }
        } else {
            val label = if (period == HistoryPeriod.YEAR) R.string.history_per_month else R.string.history_per_day
            LegendKey(stringResource(label)) { drawColumnKey(colors.primary) }
        }
        LegendKey(stringResource(R.string.history_goal_line)) {
            drawLine(
                colors.text.copy(alpha = 0.55f),
                Offset(0f, size.height / 2),
                Offset(size.width, size.height / 2),
                1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
            )
        }
    }
}

@Composable
private fun LegendKey(label: String, draw: DrawScope.() -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(width = 14.dp, height = 12.dp), onDraw = draw)
        Text(
            label,
            style = WateriTheme.typography.caption,
            color = WateriTheme.colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

private fun DrawScope.drawColumnKey(color: Color) {
    val width = 8.dp.toPx()
    drawRoundRect(color, Offset((size.width - width) / 2, 0f), size.copy(width = width), CornerRadius(2.dp.toPx()))
}
