package com.wateri.feature.settings.reminders

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.component.WateriTimePicker
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.OptionSheet
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SheetOption
import com.wateri.feature.settings.component.rememberTimeFormatter
import java.time.LocalTime

/** STATIC: user-added slots (switch + delete, "Add" opens a time picker) and the 16 default slots. */
@Composable
internal fun StaticSchedule(state: RemindersUiState, actions: ReminderActions) {
    val time = rememberTimeFormatter()
    var adding by remember { mutableStateOf(false) }
    SettingsGroup(stringResource(R.string.settings_custom_reminders)) {
        DividedRows(state.customReminders) { reminder ->
            CustomSlotRow(reminder, time(reminder.timeOfDay), actions)
        }
        if (state.customReminders.isNotEmpty()) SettingsDivider()
        SettingsRow(
            stringResource(R.string.settings_add_time),
            leadingIcon = WateriIcons.Ui.add,
            titleColor = WateriTheme.colors.primary,
            onClick = { adding = true },
        )
    }
    SettingsGroup(stringResource(R.string.settings_default_reminders)) {
        DividedRows(state.defaultReminders) { reminder ->
            ToggleRow(
                time(reminder.timeOfDay),
                reminder.isEnabled,
                { actions.onReminderEnabled(reminder, it) },
                leadingIcon = when (reminder.timeOfDay.hour) {
                    in 6..11 -> R.drawable.settings_ic_sunrise
                    in 12..17 -> WateriIcons.Ui.clock
                    else -> R.drawable.settings_ic_moon
                },
                leadingTint = if (reminder.isEnabled) WateriTheme.colors.primary else WateriTheme.colors.textSubtle,
            )
        }
    }
    if (adding) {
        val start = remember { ReminderTimes.nextFullHour(LocalTime.now()) }
        WateriTimePicker(start, onPick = actions.onAddReminder, onDismiss = { adding = false })
    }
}

/** One switch node for the whole row (no ripple), with the trash button as its own 48 dp node. */
@Composable
private fun CustomSlotRow(reminder: Reminder, timeText: String, actions: ReminderActions) {
    val deleteLabel = stringResource(R.string.settings_delete_reminder, timeText)
    ToggleRow(
        title = timeText,
        checked = reminder.isEnabled,
        onCheckedChange = { actions.onReminderEnabled(reminder, it) },
        accessory = {
            Box(
                Modifier
                    .size(48.dp)
                    .wateriClickable(pressedScale = 0.9f) { actions.onDeleteReminder(reminder) }
                    .semantics { contentDescription = deleteLabel },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(WateriIcons.Ui.trash),
                    null,
                    Modifier.size(20.dp),
                    tint = WateriTheme.colors.textMuted,
                )
            }
        },
    )
}

/** INTERVAL: window + step, with how many reminders that makes. */
@Composable
internal fun IntervalSchedule(state: RemindersUiState, actions: ReminderActions) {
    var pickInterval by remember { mutableStateOf(false) }
    SettingsGroup(
        stringResource(R.string.settings_schedule),
        footer = pluralStringResource(R.plurals.settings_interval_count, state.intervalCount, state.intervalCount),
    ) {
        WindowRows(state.settings, actions)
        SettingsDivider()
        SettingsRow(
            stringResource(R.string.settings_interval),
            leadingIcon = WateriIcons.Ui.clock,
            value = pluralStringResource(
                R.plurals.settings_every_minutes,
                state.settings.intervalMinutes,
                state.settings.intervalMinutes,
            ),
            onClick = { pickInterval = true },
        )
    }
    if (pickInterval) {
        OptionSheet(
            title = stringResource(R.string.settings_interval),
            options = ReminderSettings.ALLOWED_INTERVAL_MINUTES.map {
                SheetOption(it, pluralStringResource(R.plurals.settings_every_minutes, it, it))
            },
            selected = state.settings.intervalMinutes,
            onSelect = actions.onInterval,
            onDismiss = { pickInterval = false },
        )
    }
}

/** WATER_LEVEL: window + the "daily goal by time" checkpoints the planner derives from it. */
@Composable
internal fun WaterLevelSchedule(state: RemindersUiState, actions: ReminderActions) {
    val time = rememberTimeFormatter()
    SettingsGroup(stringResource(R.string.settings_schedule)) { WindowRows(state.settings, actions) }
    SettingsGroup(
        stringResource(R.string.settings_goal_by_time),
        subtitle = stringResource(R.string.settings_goal_by_time_sub),
    ) {
        DividedRows(state.waterLevelPlan) { point ->
            Checkpoint(point, time(point.time), state.volumeUnit)
        }
    }
}

@Composable
private fun WindowRows(settings: ReminderSettings, actions: ReminderActions) {
    val time = rememberTimeFormatter()
    var editing by remember { mutableStateOf<Boolean?>(null) }
    Row(Modifier.fillMaxWidth()) {
        ReminderTime(stringResource(R.string.settings_start_time), time(settings.start), true, {
            editing = true
        }, Modifier.weight(1f))
        ReminderTime(stringResource(R.string.settings_end_time), time(settings.end), false, {
            editing = false
        }, Modifier.weight(1f))
    }
    when (editing) {
        true -> WateriTimePicker(settings.start, onPick = actions.onStart, onDismiss = { editing = null })
        false -> WateriTimePicker(settings.end, onPick = actions.onEnd, onDismiss = { editing = null })
        null -> Unit
    }
}
