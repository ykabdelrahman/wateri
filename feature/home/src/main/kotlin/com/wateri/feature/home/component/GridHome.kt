package com.wateri.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.health.DrinkFactorSheet
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.HydrationRing
import com.wateri.core.designsystem.visual.RingSegment
import com.wateri.core.model.drink.Cup
import com.wateri.feature.home.HomeUiState
import com.wateri.feature.home.R

/**
 * The grid layout: compact progress card, every cup as a one-tap tile (plus Other drinks), then today's
 * drinks newest first. One lazy grid so the whole page scrolls together.
 */
@Composable
internal fun GridHome(
    state: HomeUiState,
    onLogCup: (Cup) -> Unit,
    onOpenOtherDrinks: () -> Unit,
    onEditLog: (Long) -> Unit,
    onOpenCups: () -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    TodayFeed(state, onEditLog, modifier, contentPadding) {
        fullWidth("header") { header() }
        fullWidth("progress") { GridProgressCard(state) }
        fullWidth("cupsHeader") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GridSectionTitle(stringResource(R.string.home_grid_cups), Modifier.weight(1f))
                Box(
                    Modifier.heightIn(min = 48.dp).wateriClickable(onClick = onOpenCups),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(if (state.grid.cups.isEmpty()) R.string.home_added else R.string.home_edit),
                        color = WateriTheme.colors.primary,
                        style = WateriTheme.typography.labelSmall,
                    )
                }
            }
        }
        items(state.grid.cups, key = { "cup${it.id}" }) { cup -> GridCupTile(cup, state.unit, onLogCup) }
        item(key = "other", span = { GridItemSpan(maxCurrentLineSpan) }) { OtherDrinksTile(onOpenOtherDrinks) }
    }
}

/** The extra height of a large split view fits the same editable entries below the quick cups. */
@Composable
internal fun TrayAndLog(state: HomeUiState, onEditLog: (Long) -> Unit, tray: @Composable () -> Unit) {
    TodayFeed(
        state,
        onEditLog,
        Modifier.fillMaxSize(),
        PaddingValues(horizontal = WateriTheme.spacing.screen, vertical = 16.dp),
    ) {
        fullWidth("tray") { tray() }
    }
}

@Composable
private fun TodayFeed(
    state: HomeUiState,
    onEditLog: (Long) -> Unit,
    modifier: Modifier,
    contentPadding: PaddingValues,
    controls: LazyGridScope.() -> Unit,
) {
    var factorInfo by rememberSaveable { mutableStateOf(false) }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(if (LocalDensity.current.fontScale > 1.3f) 205.dp else 132.dp),
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        controls()
        fullWidth("todayHeader") { GridSectionTitle(stringResource(R.string.home_grid_today)) }
        if (state.grid.logs.isEmpty()) {
            fullWidth("empty") {
                Text(
                    stringResource(R.string.home_grid_empty),
                    style = WateriTheme.typography.bodySmall,
                    color = WateriTheme.colors.textMuted,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
        items(state.grid.logs, key = { "log${it.id}" }, span = { GridItemSpan(maxLineSpan) }) { log ->
            GridLogRow(log, state.unit, onEditLog)
        }
        if (state.grid.anyCountsDifferently) {
            fullWidth("whyCounts") {
                SecondaryButton(stringResource(R.string.home_why_counts), onClick = { factorInfo = true }, quiet = true)
            }
        }
    }
    if (factorInfo) DrinkFactorSheet(state.unit, onDismiss = { factorInfo = false })
}

private fun LazyGridScope.fullWidth(key: String, content: @Composable () -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }

@Composable
private fun GridSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = WateriTheme.typography.titleSmall,
        color = WateriTheme.colors.text,
        modifier = modifier.semantics { heading() },
    )
}

/** Ring with the percentage, the day's total against the goal, and what's left. */
@Composable
private fun GridProgressCard(state: HomeUiState) {
    val colors = WateriTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    val segments = state.bands.toLayers().map { RingSegment(it.color, it.fraction * state.progress) }
    val remaining = if (state.isGoalReached) {
        stringResource(R.string.home_goal_reached)
    } else {
        stringResource(R.string.home_remaining, VolumeFormatter.format(state.remaining, state.unit, locale))
    }
    Row(
        Modifier.fillMaxWidth().clip(WateriTheme.shapes.large).background(colors.primaryContainer)
            .drawWithCache {
                val wave = Path().apply {
                    moveTo(0f, size.height * 0.89f)
                    cubicTo(
                        size.width * 0.4f,
                        size.height * 1.1f,
                        size.width * 0.6f,
                        size.height * 0.56f,
                        size.width,
                        size.height * 0.66f,
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                onDrawBehind { drawPath(wave, colors.primary.copy(alpha = 0.09f)) }
            }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                VolumeFormatter.format(state.total, state.unit, locale),
                style = WateriTheme.typography.headline,
                autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = 35.sp),
                color = colors.text,
                maxLines = 1,
            )
            Text(
                stringResource(R.string.home_ring_of_goal, VolumeFormatter.format(state.goal, state.unit, locale)),
                style = WateriTheme.typography.bodySmall,
                color = colors.text,
            )
            Text(
                remaining,
                style = WateriTheme.typography.labelSmall,
                color = if (state.isGoalReached) colors.success else colors.primary,
            )
        }
        HydrationRing(segments, Modifier.size(92.dp), strokeWidth = 10.dp, trackColor = colors.card) {
            Text(
                PercentFormatter.format(state.percent / 100.0, locale),
                style = WateriTheme.typography.numberMedium,
                autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 22.sp),
                color = colors.text,
                maxLines = 1,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 14.dp),
            )
        }
    }
}
