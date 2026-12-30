package com.wateri.feature.settings.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.wateri.core.designsystem.R as DsR
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.theme.WateriThemes
import com.wateri.core.designsystem.visual.CompanionNames
import com.wateri.feature.settings.R
import com.wateri.feature.settings.appearance.AppearanceLabels
import com.wateri.feature.settings.component.rememberTimeFormatter
import com.wateri.feature.settings.general.LanguageNames
import com.wateri.feature.settings.navigation.AboutRoute
import com.wateri.feature.settings.navigation.AdvancedRoute
import com.wateri.feature.settings.navigation.CharacterSelectionRoute
import com.wateri.feature.settings.navigation.DrinkTypesRoute
import com.wateri.feature.settings.navigation.HomeScreenRoute
import com.wateri.feature.settings.navigation.LanguageRoute
import com.wateri.feature.settings.navigation.MyCupsRoute
import com.wateri.feature.settings.navigation.NotificationPermissionRoute
import com.wateri.feature.settings.navigation.NotificationSoundsRoute
import com.wateri.feature.settings.navigation.RemindersRoute
import com.wateri.feature.settings.navigation.SettingsDestination
import com.wateri.feature.settings.navigation.ThemeRoute
import com.wateri.feature.settings.navigation.UnitsRoute
import com.wateri.feature.settings.navigation.WeekStartRoute
import com.wateri.feature.settings.reminders.SoundLabels

/** One row of the settings home: a toggle, a navigation row with its current value, or an action. */
@Composable
internal fun SettingsEntryRow(
    entry: SettingsEntry,
    state: SettingsHomeUiState,
    env: SettingsEnvironment,
    actions: SettingsHomeActions,
    onPickDayStart: () -> Unit,
    onReset: () -> Unit,
) {
    val title = stringResource(entry.title)
    val colors = WateriTheme.colors
    // Reminders that are switched on but cannot be delivered: say why, and mark the row that fixes it.
    val blocked = state.reminders.isEnabled && !env.notificationsAllowed
    val accent = when (entry) {
        SettingsEntry.RESET_DATA -> colors.danger

        SettingsEntry.REMINDERS -> if (blocked) colors.warning else colors.primary

        SettingsEntry.NOTIFICATION_PERMISSION -> if (env.notificationsAllowed) colors.success else colors.warning

        SettingsEntry.EXPORT_CSV, SettingsEntry.IMPORT_CSV,
        SettingsEntry.MY_CUPS, SettingsEntry.UNITS,
        -> colors.success

        SettingsEntry.DAY_RESET, SettingsEntry.ACHIEVEMENTS, SettingsEntry.OTHER_DRINKS -> colors.warning

        SettingsEntry.THEME, SettingsEntry.NOTIFICATION_SOUNDS, SettingsEntry.SOUNDS,
        SettingsEntry.COMPANIONS,
        -> if (colors.isDark) Color(0xFFD1B8FF) else Color(0xFF7650B7)

        else -> colors.primary
    }
    val toggle = toggleValue(entry, state)
    if (toggle != null) {
        ToggleRow(title, toggle, { actions.onToggle(entry, it) }, leadingIcon = entry.icon, leadingTint = accent)
        return
    }
    val open = { destination: SettingsDestination ->
        { actions.onNavigate(destination) }
    }
    val onClick: () -> Unit = when (entry) {
        SettingsEntry.REMINDERS -> open(RemindersRoute)

        SettingsEntry.NOTIFICATION_SOUNDS -> open(NotificationSoundsRoute)

        SettingsEntry.NOTIFICATION_PERMISSION -> open(NotificationPermissionRoute)

        SettingsEntry.MY_CUPS -> open(MyCupsRoute)

        SettingsEntry.OTHER_DRINKS -> open(DrinkTypesRoute)

        SettingsEntry.COMPANIONS -> open(CharacterSelectionRoute)

        SettingsEntry.THEME -> open(ThemeRoute)

        SettingsEntry.HOME_SCREEN -> open(HomeScreenRoute)

        SettingsEntry.LANGUAGE -> open(LanguageRoute)

        SettingsEntry.UNITS -> open(UnitsRoute)

        SettingsEntry.WEEK_START -> open(WeekStartRoute)

        SettingsEntry.DAY_RESET -> onPickDayStart

        SettingsEntry.RESET_DATA -> {
            { if (!env.dataBusy) onReset() }
        }

        SettingsEntry.ADVANCED -> open(AdvancedRoute)

        SettingsEntry.ABOUT -> open(AboutRoute)

        else -> {
            { if (!env.dataBusy) actions.onData(entry) }
        }
    }
    SettingsRow(
        title = title,
        subtitle = if (entry == SettingsEntry.REMINDERS && blocked) {
            stringResource(R.string.settings_reminders_needs_permission)
        } else {
            null
        },
        value = rowValue(entry, state, env),
        leadingIcon = entry.icon,
        leadingTint = accent,
        titleColor = if (entry == SettingsEntry.RESET_DATA) WateriTheme.colors.danger else null,
        onClick = onClick,
    )
}

private fun toggleValue(entry: SettingsEntry, state: SettingsHomeUiState): Boolean? = when (entry) {
    SettingsEntry.ACHIEVEMENTS -> state.settings.achievementNotifications
    SettingsEntry.STICKERS -> state.settings.notificationStickers
    SettingsEntry.SOUNDS -> state.settings.soundsEnabled
    SettingsEntry.HAPTICS -> state.settings.hapticsEnabled
    else -> null
}

@Composable
private fun rowValue(entry: SettingsEntry, state: SettingsHomeUiState, env: SettingsEnvironment): String? {
    val time = rememberTimeFormatter()
    return when (entry) {
        SettingsEntry.REMINDERS ->
            stringResource(
                when {
                    !state.reminders.isEnabled -> R.string.settings_off
                    !env.notificationsAllowed -> R.string.settings_reminders_paused
                    else -> R.string.settings_on
                },
            )

        SettingsEntry.NOTIFICATION_SOUNDS ->
            SoundLabels.text(state.reminders.sound)

        SettingsEntry.NOTIFICATION_PERMISSION ->
            stringResource(if (env.notificationsAllowed) R.string.settings_allowed else R.string.settings_off)

        SettingsEntry.MY_CUPS -> state.cupCount.toString()

        SettingsEntry.COMPANIONS -> stringResource(CompanionNames[state.characterId].name)

        SettingsEntry.THEME -> stringResource(WateriThemes.accent(state.settings.themeId).nameRes)

        SettingsEntry.HOME_SCREEN -> stringResource(AppearanceLabels.layout(state.settings.homeLayout))

        SettingsEntry.LANGUAGE ->
            LanguageNames.current(LocalContext.current) ?: stringResource(R.string.settings_language_system)

        SettingsEntry.UNITS -> listOf(unitSymbol(state.profile.volumeUnit), unitSymbol(state.profile.weightUnit))
            .joinToString(stringResource(DsR.string.ds_list_separator))

        SettingsEntry.WEEK_START -> AppearanceLabels.dayName(state.settings.weekStart)

        SettingsEntry.DAY_RESET -> time(state.profile.dayStartAt)

        SettingsEntry.ABOUT -> env.versionName

        else -> null
    }
}
