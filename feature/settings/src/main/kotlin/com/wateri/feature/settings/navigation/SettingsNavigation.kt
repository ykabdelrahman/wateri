package com.wateri.feature.settings.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wateri.feature.settings.about.AboutScreen
import com.wateri.feature.settings.appearance.HomeScreenSettingsScreen
import com.wateri.feature.settings.appearance.ThemeScreen
import com.wateri.feature.settings.appearance.UnitsScreen
import com.wateri.feature.settings.appearance.WeekStartScreen
import com.wateri.feature.settings.cups.EditCupScreen
import com.wateri.feature.settings.cups.MyCupsScreen
import com.wateri.feature.settings.drinks.CustomDrinkScreen
import com.wateri.feature.settings.drinks.DrinkTypesScreen
import com.wateri.feature.settings.general.AdvancedScreen
import com.wateri.feature.settings.general.LanguageContent
import com.wateri.feature.settings.home.SettingsHomeScreen
import com.wateri.feature.settings.profile.CharacterSelectionScreen
import com.wateri.feature.settings.profile.ProfileScreen
import com.wateri.feature.settings.reminders.NotificationPermissionScreen
import com.wateri.feature.settings.reminders.NotificationSoundsScreen
import com.wateri.feature.settings.reminders.ReminderAdvancedScreen
import com.wateri.feature.settings.reminders.ReminderMessagesScreen
import com.wateri.feature.settings.reminders.ReminderWeekDaysScreen
import com.wateri.feature.settings.reminders.RemindersScreen
import com.wateri.feature.settings.update.UpdateScreen

/**
 * Registers the Settings tab ([SettingsRoute]) and every settings sub-screen. `:app` supplies navigation:
 * [onNavigate] pushes a [SettingsDestination], [onBack] pops, [onOpenDesignGallery] opens the design gallery
 * (Settings › Advanced › Design gallery); `:app` passes null in release builds, which hides the row.
 */
fun NavGraphBuilder.settingsScreen(
    onNavigate: (SettingsDestination) -> Unit,
    onBack: () -> Unit,
    onOpenDesignGallery: (() -> Unit)?,
    inAppUpdates: Boolean,
) {
    composable<SettingsRoute> { SettingsHomeScreen(onNavigate = onNavigate) }
    composable<ProfileRoute> {
        ProfileScreen(onOpenCharacters = { onNavigate(CharacterSelectionRoute) }, onBack = onBack)
    }
    composable<CharacterSelectionRoute> { CharacterSelectionScreen(onBack) }
    composable<MyCupsRoute> { MyCupsScreen(onOpen = onNavigate, onBack = onBack) }
    composable<EditCupRoute> { EditCupScreen(onBack) }
    composable<DrinkTypesRoute> {
        DrinkTypesScreen(onOpenCustom = { id -> onNavigate(CustomDrinkRoute(id)) }, onBack = onBack)
    }
    composable<CustomDrinkRoute> { CustomDrinkScreen(onBack) }
    composable<ThemeRoute> { ThemeScreen(onBack) }
    composable<HomeScreenRoute> { HomeScreenSettingsScreen(onBack) }
    composable<LanguageRoute> { LanguageContent(onBack) }
    composable<UnitsRoute> { UnitsScreen(onBack) }
    composable<WeekStartRoute> { WeekStartScreen(onBack) }
    composable<AdvancedRoute> { AdvancedScreen(onOpenDesignGallery, onBack) }
    composable<AboutRoute> {
        AboutScreen(
            onOpenUpdates = if (inAppUpdates) {
                { onNavigate(UpdateRoute) }
            } else {
                null
            },
            onBack = onBack,
        )
    }
    composable<UpdateRoute> {
        if (inAppUpdates) {
            UpdateScreen(onBack)
        } else {
            // A device switching builds can restore a back stack that contained the update screen.
            AboutScreen(onOpenUpdates = null, onBack = onBack)
        }
    }
    composable<RemindersRoute> { RemindersScreen(onNavigate, onBack) }
    composable<ReminderMessagesRoute> { ReminderMessagesScreen(onBack) }
    composable<ReminderWeekDaysRoute> { ReminderWeekDaysScreen(onBack) }
    composable<ReminderAdvancedRoute> { ReminderAdvancedScreen(onBack) }
    composable<NotificationSoundsRoute> { NotificationSoundsScreen(onBack) }
    composable<NotificationPermissionRoute> { NotificationPermissionScreen(onBack) }
}
