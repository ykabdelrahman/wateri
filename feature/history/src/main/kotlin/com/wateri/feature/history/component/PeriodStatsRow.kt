package com.wateri.feature.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.history.HistoryFormats
import com.wateri.feature.history.PeriodStats
import com.wateri.feature.history.R

@Composable
internal fun PeriodStatsRow(stats: PeriodStats, formats: HistoryFormats, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val total = stringResource(R.string.history_total) to formats.volume(stats.total)
    val goal = stringResource(R.string.history_goal_days) to pluralStringResource(
        R.plurals.history_goal_days_value,
        stats.elapsedDays,
        stats.goalDays,
        stats.elapsedDays,
    )
    val streak = stringResource(R.string.history_best_streak) to
        pluralStringResource(R.plurals.history_days, stats.bestStreak, stats.bestStreak)
    val tiles = listOf(total, goal, streak)
    val glyphs = listOf(R.drawable.ic_drops, WateriIcons.Ui.check, R.drawable.ic_flame)
    val tints = listOf(colors.primary, colors.success, colors.warning)
    WateriCard(modifier.fillMaxWidth(), contentPadding = 16.dp) {
        if (LocalDensity.current.fontScale > 1.25f) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                tiles.forEachIndexed { index, (label, value) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Glyph(glyphs[index], tints[index])
                        Stat(label, value)
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                tiles.forEachIndexed { index, (label, value) ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Glyph(glyphs[index], tints[index])
                        Stat(label, value)
                    }
                }
            }
        }
    }
}

@Composable
private fun Glyph(icon: Int, color: Color) {
    Icon(
        painterResource(icon),
        null,
        Modifier.size(36.dp).background(color.copy(alpha = 0.12f), WateriTheme.shapes.circle).padding(8.dp),
        tint = color,
    )
}

@Composable
private fun Stat(label: String, value: String) {
    val colors = WateriTheme.colors
    Column(Modifier.clearAndSetSemantics { contentDescription = "$label, $value" }) {
        Text(label, style = WateriTheme.typography.caption, color = colors.textMuted)
        Text(
            value,
            style = WateriTheme.typography.numberMedium,
            color = colors.text,
            maxLines = 3,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
