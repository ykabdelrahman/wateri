package com.wateri.feature.settings.reminders

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.reminder.ReminderType
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.OptionSheet
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import com.wateri.feature.settings.component.SheetOption
import com.wateri.feature.settings.navigation.NotificationPermissionRoute
import com.wateri.feature.settings.navigation.ReminderAdvancedRoute
import com.wateri.feature.settings.navigation.ReminderMessagesRoute
import com.wateri.feature.settings.navigation.ReminderWeekDaysRoute
import com.wateri.feature.settings.navigation.SettingsDestination

/**
 * Reminders: master switch, type, message / week days / reminder options rows, then the schedule of the chosen type
 * (static slots, interval window or water-level checkpoints). When muted, link directly to the permission screen.
 */
@Composable
internal fun RemindersContent(
    state: RemindersUiState,
    actions: ReminderActions,
    onNavigate: (SettingsDestination) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    notificationsAllowed: Boolean = true,
) {
    var pickType by remember { mutableStateOf(false) }
    val settings = state.settings
    SettingsScaffold(stringResource(R.string.settings_reminders), onBack, modifier) {
        WateriCard(Modifier.fillMaxWidth()) {
            ToggleRow(
                stringResource(R.string.settings_drink_reminders),
                settings.isEnabled,
                actions.onEnabled,
                leadingIcon = R.drawable.settings_ic_bell,
            )
            if (settings.isEnabled && !notificationsAllowed) {
                SettingsDivider(inset = true)
                SettingsRow(
                    stringResource(R.string.settings_reminders_allow),
                    subtitle = stringResource(R.string.settings_reminders_paused_body),
                    leadingIcon = R.drawable.settings_ic_info,
                    leadingTint = WateriTheme.colors.warning,
                    onClick = { onNavigate(NotificationPermissionRoute) },
                )
            }
            SettingsDivider()
            WeekStrip(state) { onNavigate(ReminderWeekDaysRoute) }
        }
        SettingsGroup(title = null) {
            SettingsRow(
                stringResource(ReminderLabels.type(settings.type)),
                subtitle = stringResource(ReminderLabels.typeDescription(settings.type)),
                leadingIcon = typeIcon(settings.type),
                onClick = { pickType = true },
            )
            SettingsDivider(inset = true)
            SettingsRow(
                stringResource(R.string.settings_notification_message),
                value = settings.messages.count { it.isActive }.toString(),
                leadingIcon = R.drawable.settings_ic_message,
                leadingTint = WateriTheme.colors.success,
                onClick = { onNavigate(ReminderMessagesRoute) },
            )
            SettingsDivider(inset = true)
            SettingsRow(
                stringResource(R.string.settings_reminder_options),
                leadingIcon = R.drawable.settings_ic_tune,
                onClick = { onNavigate(ReminderAdvancedRoute) },
            )
        }
        when (settings.type) {
            ReminderType.STATIC -> StaticSchedule(state, actions)
            ReminderType.INTERVAL -> IntervalSchedule(state, actions)
            ReminderType.WATER_LEVEL -> WaterLevelSchedule(state, actions)
        }
    }
    if (pickType) {
        OptionSheet(
            title = stringResource(R.string.settings_reminder_type_choose),
            options = ReminderType.entries.map {
                SheetOption(
                    it,
                    stringResource(ReminderLabels.type(it)),
                    stringResource(ReminderLabels.typeDescription(it)),
                    typeIcon(it),
                )
            },
            selected = settings.type,
            onSelect = actions.onType,
            onDismiss = { pickType = false },
        )
    }
}

private fun typeIcon(type: ReminderType): Int = when (type) {
    ReminderType.STATIC -> R.drawable.settings_ic_bell
    ReminderType.INTERVAL -> WateriIcons.Ui.clock
    ReminderType.WATER_LEVEL -> R.drawable.settings_ic_level
}
