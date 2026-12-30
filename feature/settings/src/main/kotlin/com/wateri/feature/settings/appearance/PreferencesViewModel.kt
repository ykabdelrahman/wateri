package com.wateri.feature.settings.appearance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.usecase.UpdateProfileUseCase
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.appearance.ThemeId
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PreferencesUiState(
    val loading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val profile: Profile = ProfileDefaults.PROFILE,
)

/**
 * Appearance, home screen, units and week start. App settings apply live (Home and the theme observe
 * them); unit changes go through [UpdateProfileUseCase] because reminder texts format volumes in them.
 */
@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val settings: SettingsRepository,
    profiles: ProfileRepository,
    private val updateProfile: UpdateProfileUseCase,
) : ViewModel() {
    val uiState: StateFlow<PreferencesUiState> = combine(settings.observe(), profiles.observe()) { app, profile ->
        PreferencesUiState(loading = false, settings = app, profile = profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), PreferencesUiState())

    fun setTheme(id: ThemeId) = update { it.copy(themeId = id) }

    fun setDarkMode(mode: DarkMode) = update { it.copy(darkMode = mode) }

    fun setHomeLayout(layout: HomeLayout) = update { it.copy(homeLayout = layout) }

    fun setShowCalendar(on: Boolean) = update { it.copy(showCalendar = on) }

    fun setShakeToUndo(on: Boolean) = update { it.copy(shakeToUndo = on) }

    fun setWaterFillTilt(on: Boolean) = update { it.copy(waterFillTilt = on) }

    fun setColorFill(on: Boolean) = update { it.copy(colorFill = on) }

    fun setGroupFillByType(on: Boolean) = update { it.copy(groupFillByType = on) }

    fun setWeekStart(day: DayOfWeek) = update { it.copy(weekStart = day) }

    fun setVolumeUnit(unit: VolumeUnit) {
        viewModelScope.launch { updateProfile { it.copy(volumeUnit = unit) } }
    }

    fun setWeightUnit(unit: WeightUnit) {
        viewModelScope.launch { updateProfile { it.copy(weightUnit = unit) } }
    }

    private fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { settings.update(transform) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
