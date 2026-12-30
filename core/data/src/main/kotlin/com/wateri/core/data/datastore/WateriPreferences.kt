package com.wateri.core.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.wateri.core.common.locale.WeekendDays
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.reminder.ReminderSettings
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The structured values kept in the `wateri_settings` Preferences DataStore. Until app settings are first written,
 * the week starts on the locale's first day ([WeekendDays]); the first write stores it like any other choice.
 */
@Singleton
class WateriPreferences @Inject constructor(dataStore: DataStore<Preferences>, week: WeekendDays) {
    val profile = JsonPreference(
        dataStore = dataStore,
        key = "profile",
        default = { ProfileDefaults.PROFILE },
        encode = { WateriJson.encodeToString(ProfileDto.serializer(), it.toDto()) },
        decode = { WateriJson.decodeFromString(ProfileDto.serializer(), it).toModel() },
    )

    val appSettings = JsonPreference(
        dataStore = dataStore,
        key = "app_settings",
        default = { AppSettings(weekStart = week.firstDayOfWeek()) },
        encode = { WateriJson.encodeToString(AppSettingsDto.serializer(), it.toDto()) },
        decode = { WateriJson.decodeFromString(AppSettingsDto.serializer(), it).toModel(week.firstDayOfWeek()) },
    )

    val reminderSettings = JsonPreference(
        dataStore = dataStore,
        key = "reminder_settings",
        default = { ReminderSettings() },
        encode = { WateriJson.encodeToString(ReminderSettingsDto.serializer(), it.toDto()) },
        decode = { WateriJson.decodeFromString(ReminderSettingsDto.serializer(), it).toModel() },
    )

    companion object {
        const val FILE_NAME = "wateri_settings"
    }
}
