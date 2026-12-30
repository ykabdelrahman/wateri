package com.wateri.feature.settings.reminders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.Decorative
import java.time.format.TextStyle

/** The strip is one link to the full week editor. The individual days there have switches. */
@Composable
internal fun WeekStrip(state: RemindersUiState, onClick: (() -> Unit)? = null) {
    val colors = WateriTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    val selected = state.settings.weekDays
    val summary = ReminderLabels.weekDaysSummary(selected, state.weekStart)
    val title = stringResource(R.string.settings_week_days)
    val target = if (onClick == null) Modifier else Modifier.wateriClickable(onClickLabel = title, onClick = onClick)
    Column(
        target.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                summary,
                style = WateriTheme.typography.label,
                color = colors.text,
                modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = "$title, $summary" },
            )
            if (onClick !=
                null
            ) {
                Icon(painterResource(WateriIcons.Ui.chevronRight), null, Modifier.size(18.dp), colors.textMuted)
            }
        }
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ReminderLabels.orderedDays(state.weekStart).forEach { day ->
                val active = day in selected
                Box(
                    Modifier.weight(1f).height(38.dp)
                        .background(if (active) colors.primary else colors.surfaceVariant, WateriTheme.shapes.small),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        day.getDisplayName(TextStyle.NARROW, locale),
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(10.sp, 16.sp),
                        style = WateriTheme.typography.label,
                        color = if (active) colors.onPrimary else colors.textMuted,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ReminderTime(
    label: String,
    time: String,
    start: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    Column(
        modifier.wateriClickable(onClickLabel = label, onClick = onClick).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val tint = if (start) colors.warning else colors.primary
        Icon(
            painterResource(if (start) R.drawable.settings_ic_sunrise else R.drawable.settings_ic_moon),
            null,
            Modifier.size(38.dp).background(tint.copy(alpha = 0.12f), WateriTheme.shapes.circle).padding(8.dp),
            tint,
        )
        Text(label, style = WateriTheme.typography.bodySmall, color = colors.textMuted)
        Text(
            time,
            style = WateriTheme.typography.title,
            color = colors.text,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(13.sp, 23.sp),
        )
    }
}

@Composable
internal fun Checkpoint(point: WaterLevelPoint, time: String, unit: VolumeUnit) {
    val colors = WateriTheme.colors
    val level = point.percent / 100f
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(time, style = WateriTheme.typography.label, color = colors.text)
            Box(Modifier.fillMaxWidth().height(7.dp).background(colors.track, WateriTheme.shapes.pill)) {
                Box(
                    Modifier.fillMaxWidth(level.coerceIn(0f, 1f)).height(7.dp)
                        .background(colors.primary, WateriTheme.shapes.pill),
                )
            }
        }
        Column(Modifier.weight(0.75f), horizontalAlignment = Alignment.End) {
            Text(
                VolumeFormatter.format(point.amount, unit),
                style = WateriTheme.typography.numberMedium,
                color = colors.text,
            )
            Text(
                PercentFormatter.format(level.toDouble()),
                style = WateriTheme.typography.labelSmall,
                color = colors.primary,
            )
        }
    }
}

@Composable
internal fun MessagePreview(text: String, sticker: CharacterId?) {
    val colors = WateriTheme.colors
    WateriCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (sticker != null) {
                Decorative {
                    WaterFillCharacter(0f, emptyList(), Modifier.width(68.dp), character = sticker)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.settings_example),
                    style = WateriTheme.typography.labelSmall,
                    color = colors.primary,
                )
                Text(text, style = WateriTheme.typography.body, color = colors.text)
            }
        }
    }
}
