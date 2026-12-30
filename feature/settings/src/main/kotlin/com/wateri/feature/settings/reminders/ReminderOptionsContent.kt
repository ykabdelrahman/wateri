package com.wateri.feature.settings.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.common.locale.LocaleWeek
import com.wateri.core.designsystem.component.ChoiceChip
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.component.WateriTimePicker
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.WeekDayPreset
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.OptionSheet
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import com.wateri.feature.settings.component.SheetOption
import com.wateri.feature.settings.component.rememberTimeFormatter

/**
 * Week days: shortcuts for every day, weekdays and the weekend (by the locale's weekend, see `LocaleWeek`), then one
 * switch per day in the user's week order.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReminderWeekDaysContent(state: RemindersUiState, actions: ReminderActions, onBack: () -> Unit) {
    val weekend = LocaleWeek.weekend(LocalConfiguration.current.locales[0])
    val selected = WeekDayPreset.of(state.settings.weekDays, weekend)
    SettingsScaffold(stringResource(R.string.settings_week_days), onBack) {
        WateriCard(Modifier.fillMaxWidth()) { WeekStrip(state) }
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WeekDayPreset.entries.forEach { preset ->
                ChoiceChip(
                    label = stringResource(ReminderLabels.preset(preset)),
                    selected = preset == selected,
                    onClick = { actions.onWeekDays(preset.days(weekend)) },
                )
            }
        }
        SettingsGroup(title = null, footer = stringResource(R.string.settings_week_days_footer)) {
            DividedRows(ReminderLabels.orderedDays(state.weekStart)) { day ->
                ToggleRow(ReminderLabels.dayName(day), day in state.settings.weekDays, { actions.onWeekDay(day) })
            }
        }
    }
}

/**
 * Reminder options: stop at 100 %, skip reminders for N minutes after a drink (the minutes row only while skipping is
 * on), the daily summary and its time (only while it is on), and the alarm-clock mode.
 */
@Composable
internal fun ReminderAdvancedContent(state: RemindersUiState, actions: ReminderActions, onBack: () -> Unit) {
    var pickSnooze by remember { mutableStateOf(false) }
    var pickSummaryTime by remember { mutableStateOf(false) }
    var pickAlarmClock by remember { mutableStateOf(false) }
    val settings = state.settings
    val time = rememberTimeFormatter()
    SettingsScaffold(stringResource(R.string.settings_reminder_options), onBack) {
        SettingsGroup(title = null, footer = stringResource(R.string.settings_stop_at_goal_footer)) {
            ToggleRow(
                stringResource(R.string.settings_stop_at_goal),
                settings.stopAtGoal,
                actions.onStopAtGoal,
                leadingIcon = R.drawable.settings_ic_trophy,
            )
        }
        SettingsGroup(
            stringResource(R.string.settings_skip_reminders),
            footer = if (state.snoozeEnabled) {
                pluralStringResource(R.plurals.settings_skip_footer, state.snoozeMinutes, state.snoozeMinutes)
            } else {
                stringResource(R.string.settings_skip_footer_off)
            },
        ) {
            ToggleRow(
                stringResource(R.string.settings_skip_after_log),
                state.snoozeEnabled,
                actions.onSnoozeEnabled,
                leadingIcon = WateriIcons.Ui.clock,
            )
            if (state.snoozeEnabled) {
                SettingsDivider()
                SettingsRow(
                    stringResource(R.string.settings_snooze_for),
                    value = pluralStringResource(R.plurals.settings_minutes, state.snoozeMinutes, state.snoozeMinutes),
                    onClick = { pickSnooze = true },
                )
            }
        }
        SettingsGroup(title = null, footer = stringResource(R.string.settings_summary_footer)) {
            ToggleRow(
                stringResource(R.string.settings_summary),
                settings.summaryEnabled,
                actions.onSummary,
                leadingIcon = R.drawable.settings_ic_message,
            )
            if (settings.summaryEnabled) {
                SettingsDivider()
                SettingsRow(
                    stringResource(R.string.settings_summary_time),
                    value = time(settings.summaryAt),
                    onClick = { pickSummaryTime = true },
                )
            }
        }
        SettingsGroup(title = null, footer = stringResource(R.string.settings_alarm_clock_footer)) {
            SettingsRow(
                stringResource(R.string.settings_alarm_clock),
                leadingIcon = R.drawable.settings_ic_bell,
                value = stringResource(ReminderLabels.alarmClockMode(settings.alarmClockMode)),
                onClick = { pickAlarmClock = true },
            )
        }
    }
    if (pickSnooze) {
        OptionSheet(
            title = stringResource(R.string.settings_snooze_for),
            options = RemindersViewModel.SNOOZE_OPTIONS.map {
                SheetOption(it, pluralStringResource(R.plurals.settings_minutes, it, it))
            },
            selected = state.snoozeMinutes,
            onSelect = actions.onSnoozeMinutes,
            onDismiss = { pickSnooze = false },
        )
    }
    if (pickSummaryTime) {
        WateriTimePicker(settings.summaryAt, onPick = actions.onSummaryTime, onDismiss = { pickSummaryTime = false })
    }
    if (pickAlarmClock) {
        AlarmClockSheet(settings.alarmClockMode, actions.onAlarmClockMode) { pickAlarmClock = false }
    }
}

@Composable
private fun AlarmClockSheet(selected: AlarmClockMode, onSelect: (AlarmClockMode) -> Unit, onDismiss: () -> Unit) {
    OptionSheet(
        title = stringResource(R.string.settings_alarm_clock),
        options = AlarmClockMode.entries.map {
            SheetOption(
                it,
                stringResource(ReminderLabels.alarmClockMode(it)),
                subtitle = stringResource(ReminderLabels.alarmClockModeDescription(it)),
            )
        },
        selected = selected,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}
