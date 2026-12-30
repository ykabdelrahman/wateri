package com.wateri.feature.settings.home

import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.reminder.ReminderSettings

/** Everything the settings home shows; rows read their values from here. */
data class SettingsHomeUiState(
    val loading: Boolean = true,
    val query: String = "",
    val profile: Profile = ProfileDefaults.PROFILE,
    val settings: AppSettings = AppSettings(),
    val reminders: ReminderSettings = ReminderSettings(),
    val cupCount: Int = 0,
) {
    val characterId: CharacterId get() = profile.characterId
}
