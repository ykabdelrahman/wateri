package com.wateri.feature.onboarding

import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.profile.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeProfileRepository(initial: Profile = ProfileDefaults.PROFILE) : ProfileRepository {
    val state = MutableStateFlow(initial)

    override fun observe(): Flow<Profile> = state

    override suspend fun get(): Profile = state.value

    override suspend fun update(transform: (Profile) -> Profile) {
        state.value = transform(state.value)
    }
}

class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {
    val state = MutableStateFlow(initial)

    override fun observe(): Flow<AppSettings> = state

    override suspend fun get(): AppSettings = state.value

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        state.value = transform(state.value)
    }
}

class FakeReminderScheduler : ReminderScheduler {
    var rescheduleCount = 0

    override suspend fun rescheduleAll() {
        rescheduleCount++
    }

    override suspend fun cancelAll() = Unit
}
