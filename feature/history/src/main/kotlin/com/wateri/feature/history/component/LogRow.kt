package com.wateri.feature.history.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.text.countsAs
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.history.HistoryFormats
import com.wateri.feature.history.LogItem
import com.wateri.feature.history.R

/**
 * "Smoothie · 420 ml / 6:45 PM" ("Coffee · 250 ml · counts as 225 ml" when the factor is not 1) with its share of
 * the daily goal and a mini ring. Tap to edit.
 */
@Composable
internal fun LogRow(item: LogItem, formats: HistoryFormats, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val volume = countsAs(item.volume, item.hydrated, formats.unit)
    val time = formats.time(item.time)
    val percent = PercentFormatter.format(item.percentOfGoal, formats.locale)
    val description = stringResource(R.string.history_log_row, drinkName(item.name), volume, time, percent)
    val editLabel = stringResource(R.string.history_edit_log, drinkName(item.name))
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .wateriClickable(pressedScale = 0.985f, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                onClick(label = editLabel) {
                    onClick()
                    true
                }
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DrinkGlyph(item.icon, item.colorHex, size = 46.dp)
        Spacer(Modifier.width(12.dp))
        // Same rule as SettingsRow: at large text the percent moves under the name instead of squeezing it.
        val stacked = LocalDensity.current.fontScale > STACK_FONT_SCALE
        Column(Modifier.weight(1f)) {
            Text(
                "${drinkName(item.name)} · $volume",
                style = WateriTheme.typography.label,
                color = colors.text,
                maxLines = if (stacked) 3 else 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                time,
                style = WateriTheme.typography.bodySmall,
                color = colors.textMuted,
                maxLines = 1,
                softWrap = false,
            )
            if (stacked) {
                Text(percent, style = WateriTheme.typography.labelSmall, color = colors.text)
            }
        }
        if (!stacked) {
            Column(Modifier.padding(horizontal = 10.dp), horizontalAlignment = Alignment.End) {
                Text(percent, style = WateriTheme.typography.labelSmall, color = colors.primary)
                Text(
                    stringResource(R.string.history_daily_goal),
                    style = WateriTheme.typography.caption,
                    color = colors.textMuted,
                )
            }
        } else {
            Spacer(Modifier.width(10.dp))
        }
        Icon(painterResource(WateriIcons.Ui.chevronRight), null, Modifier.size(18.dp), tint = colors.textMuted)
    }
}

/** From font size 1.3 the percent goes under the name, as in SettingsRow. */
private const val STACK_FONT_SCALE = 1.25f
