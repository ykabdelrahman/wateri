package com.wateri.feature.settings.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.usecase.UpdateProfileUseCase
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.WeightUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Profile and character picker. Edits go through [UpdateProfileUseCase], which recomputes an automatic
 * goal and re-arms reminders (their messages and water-level amounts depend on the goal).
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    profiles: ProfileRepository,
    private val updateProfile: UpdateProfileUseCase,
) : ViewModel() {
    val uiState: StateFlow<ProfileUiState> = profiles.observe()
        .map { ProfileUiState(loading = false, profile = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ProfileUiState())

    fun setName(name: String) = update { it.copy(name = name.trim().take(MAX_NAME)) }

    fun setGender(gender: Gender) = update { it.copy(gender = gender) }

    fun setWeight(weightKg: Double, unit: WeightUnit) =
        update { it.copy(weightKg = weightKg.coerceIn(MIN_KG, MAX_KG), weightUnit = unit) }

    fun setActivity(level: ActivityLevel) = update { it.copy(activityLevel = level) }

    fun setClimate(climate: Climate) = update { it.copy(climate = climate) }

    /** A goal typed by the user sticks until "Use suggested" ([useSuggestedGoal]). */
    fun setManualGoal(goal: Milliliters) {
        if (goal.value in GOAL_RANGE_ML) update { it.copy(goal = goal, goalIsManual = true) }
    }

    fun useSuggestedGoal() = update { it.copy(goalIsManual = false) }

    fun setCharacter(id: CharacterId) = update { it.copy(characterId = id) }

    private fun update(transform: (Profile) -> Profile) {
        viewModelScope.launch { updateProfile(transform) }
    }

    companion object {
        const val MIN_KG = 30.0
        const val MAX_KG = 200.0
        const val MAX_NAME = 30

        /** A manual goal must be a plausible daily amount (0.5–10 L). */
        val GOAL_RANGE_ML = 500.0..10_000.0
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
