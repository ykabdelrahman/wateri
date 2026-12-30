package com.wateri.feature.settings.preview

import androidx.compose.runtime.Composable
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderDefaults
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderType
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.cups.CupForm
import com.wateri.feature.settings.cups.CupsUiState
import com.wateri.feature.settings.cups.EditCupActions
import com.wateri.feature.settings.cups.EditCupContent
import com.wateri.feature.settings.cups.EditCupUiState
import com.wateri.feature.settings.cups.MyCupsContent
import com.wateri.feature.settings.home.SettingsEnvironment
import com.wateri.feature.settings.home.SettingsHomeActions
import com.wateri.feature.settings.home.SettingsHomeContent
import com.wateri.feature.settings.home.SettingsHomeUiState
import com.wateri.feature.settings.reminders.ReminderActions
import com.wateri.feature.settings.reminders.ReminderMessagesContent
import com.wateri.feature.settings.reminders.ReminderPreview
import com.wateri.feature.settings.reminders.RemindersContent
import com.wateri.feature.settings.reminders.RemindersUiState
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

internal val previewProfile = ProfileDefaults.PROFILE.copy(name = "omar")

@ThemePreviews
@Composable
private fun SettingsHomePreview() = WateriTheme {
    SettingsHomeContent(
        state = SettingsHomeUiState(loading = false, profile = previewProfile, cupCount = 4),
        env = SettingsEnvironment(notificationsAllowed = true, versionName = "1.0.0 (1)"),
        actions = SettingsHomeActions(),
    )
}

@ThemePreviews
@Composable
private fun SettingsSearchPreview() = WateriTheme {
    SettingsHomeContent(
        state = SettingsHomeUiState(loading = false, query = "time", profile = previewProfile),
        env = SettingsEnvironment(),
        actions = SettingsHomeActions(),
    )
}

internal fun previewReminders(type: ReminderType): RemindersUiState {
    val settings = ReminderSettings(type = type)
    val slots = (
        ReminderDefaults.STATIC_TIMES.map { it to true } +
            ReminderDefaults.DISABLED_STATIC_TIMES.map { it to false }
        )
        .sortedBy { it.first }
        .mapIndexed { i, (time, on) -> Reminder(i + 1L, time, on, isDefault = true) }
    val day = LocalDate.of(2026, 10, 21)
    return RemindersUiState(
        loading = false,
        settings = settings,
        customReminders = listOf(Reminder(40, LocalTime.of(10, 15), true, isDefault = false)),
        defaultReminders = slots,
        waterLevelPlan = ReminderPreview.waterLevel(
            settings,
            previewProfile.goal,
            day,
            ZoneOffset.UTC,
            LocalTime.MIDNIGHT,
        ),
        intervalCount = 12,
        goal = previewProfile.goal,
        name = "omar",
    )
}

@ThemePreviews
@Composable
private fun RemindersStaticPreview() = WateriTheme {
    RemindersContent(previewReminders(ReminderType.STATIC), ReminderActions(), onNavigate = {}, onBack = {})
}

@ThemePreviews
@Composable
private fun RemindersWaterLevelPreview() = WateriTheme {
    RemindersContent(previewReminders(ReminderType.WATER_LEVEL), ReminderActions(), onNavigate = {}, onBack = {})
}

@ThemePreviews
@Composable
private fun ReminderMessagesPreview() = WateriTheme {
    ReminderMessagesContent(previewReminders(ReminderType.STATIC), ReminderActions(), onBack = {})
}

@ThemePreviews
@Composable
private fun MyCupsPreview() = WateriTheme {
    MyCupsContent(CupsUiState(loading = false, cups = DefaultCups.all), onOpen = {}, onReorder = {}, onBack = {})
}

@ThemePreviews
@Composable
private fun EditCupPreview() = WateriTheme {
    val tea = DrinkCatalog.byId(DrinkCatalog.TEA_ID)!!
    EditCupContent(
        EditCupUiState(
            loading = false,
            isNew = false,
            form = CupForm.of(DefaultCups.all[1], VolumeUnit.ML),
            drinkTypes = listOf(tea),
            canDelete = true,
        ),
        EditCupActions(),
        onBack = {},
    )
}
