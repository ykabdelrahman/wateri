package com.wateri.feature.settings.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.usecase.UpdateProfileUseCase
import com.wateri.core.model.appearance.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The Settings tab: live values for every row, the search query and the inline toggles. */
@HiltViewModel
class SettingsHomeViewModel @Inject constructor(
    profiles: ProfileRepository,
    reminders: ReminderRepository,
    cups: CupRepository,
    private val settings: SettingsRepository,
    private val updateProfile: UpdateProfileUseCase,
) : ViewModel() {
    private val query = MutableStateFlow("")

    val uiState: StateFlow<SettingsHomeUiState> = combine(
        query,
        profiles.observe(),
        settings.observe(),
        reminders.observeSettings(),
        cups.observeActive(),
    ) { q, profile, app, reminder, cupList ->
        SettingsHomeUiState(
            loading = false,
            query = q,
            profile = profile,
            settings = app,
            reminders = reminder,
            cupCount = cupList.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SettingsHomeUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun setAchievementNotifications(on: Boolean) = updateSettings { it.copy(achievementNotifications = on) }

    fun setStickers(on: Boolean) = updateSettings { it.copy(notificationStickers = on) }

    fun setSounds(on: Boolean) = updateSettings { it.copy(soundsEnabled = on) }

    fun setHaptics(on: Boolean) = updateSettings { it.copy(hapticsEnabled = on) }

    /** The day rolls over at [time]; the use case re-arms the day-reset alarm and every reminder. */
    fun setDayStart(time: LocalTime) {
        viewModelScope.launch { updateProfile { it.copy(dayStartAt = time) } }
    }

    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { settings.update(transform) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
