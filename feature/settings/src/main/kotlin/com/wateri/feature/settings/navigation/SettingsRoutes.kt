package com.wateri.feature.settings.navigation

import kotlinx.serialization.Serializable

/** Every screen of the settings graph. Screens navigate by handing one of these to `onNavigate`. */
sealed interface SettingsDestination

/** The Settings tab (search + every group). */
@Serializable
data object SettingsRoute : SettingsDestination

@Serializable
data object ProfileRoute : SettingsDestination

@Serializable
data object CharacterSelectionRoute : SettingsDestination

@Serializable
data object RemindersRoute : SettingsDestination

@Serializable
data object ReminderMessagesRoute : SettingsDestination

@Serializable
data object ReminderWeekDaysRoute : SettingsDestination

@Serializable
data object ReminderAdvancedRoute : SettingsDestination

@Serializable
data object NotificationSoundsRoute : SettingsDestination

@Serializable
data object NotificationPermissionRoute : SettingsDestination

@Serializable
data object MyCupsRoute : SettingsDestination

/** [cupId] = [NEW] adds a cup. */
@Serializable
data class EditCupRoute(val cupId: Long = NEW) : SettingsDestination {
    companion object {
        const val NEW = 0L

        /** Saved-state key of [cupId] (the property name, as typed navigation stores it). */
        const val CUP_ID = "cupId"
    }
}

@Serializable
data object DrinkTypesRoute : SettingsDestination

/** [drinkTypeId] = [NEW] adds a custom drink; otherwise edits (or deletes) that custom drink. */
@Serializable
data class CustomDrinkRoute(val drinkTypeId: Long = NEW) : SettingsDestination {
    companion object {
        const val NEW = 0L

        /** Saved-state key of [drinkTypeId]. */
        const val DRINK_TYPE_ID = "drinkTypeId"
    }
}

@Serializable
data object ThemeRoute : SettingsDestination

@Serializable
data object HomeScreenRoute : SettingsDestination

@Serializable
data object LanguageRoute : SettingsDestination

@Serializable
data object UnitsRoute : SettingsDestination

@Serializable
data object WeekStartRoute : SettingsDestination

@Serializable
data object AdvancedRoute : SettingsDestination

@Serializable
data object AboutRoute : SettingsDestination

@Serializable
data object UpdateRoute : SettingsDestination
