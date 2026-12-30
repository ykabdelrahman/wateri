package com.wateri.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.usecase.CompleteOnboardingUseCase
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import com.wateri.feature.onboarding.OnboardingUiState.Companion.CALCULATION_CHECKS
import com.wateri.feature.onboarding.OnboardingUiState.Companion.MAX_NAME_LENGTH
import com.wateri.feature.onboarding.OnboardingUiState.Companion.VALUE_PAGES
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Drives the onboarding state machine. Lives across rotation, so answers are never lost mid-flow. */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val profiles: ProfileRepository,
    private val completeOnboarding: CompleteOnboardingUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    private var calculationJob: Job? = null

    fun onContinue() {
        val state = _uiState.value
        if (!state.canContinue) return
        when (state.step) {
            OnboardingStep.VALUES -> if (state.valuePage < VALUE_PAGES - 1) {
                _uiState.update { it.copy(valuePage = it.valuePage + 1) }
            } else {
                go(OnboardingStep.NAME)
            }

            OnboardingStep.CLIMATE -> startCalculating()

            OnboardingStep.PERMISSIONS -> finish()

            else -> go(OnboardingStep.entries[state.step.ordinal + 1])
        }
    }

    /** Returns false when there is nowhere to go back to (the activity should handle back). */
    fun onBack(): Boolean {
        val state = _uiState.value
        val target = when (state.step) {
            OnboardingStep.WELCOME -> return false

            OnboardingStep.VALUES -> if (state.valuePage > 0) {
                _uiState.update { it.copy(valuePage = it.valuePage - 1) }
                return true
            } else {
                OnboardingStep.WELCOME
            }

            OnboardingStep.CALCULATING, OnboardingStep.GOAL -> OnboardingStep.CLIMATE

            else -> OnboardingStep.entries[state.step.ordinal - 1]
        }
        calculationJob?.cancel()
        go(target, forward = false)
        return true
    }

    fun onValuePageChange(page: Int) = _uiState.update { it.copy(valuePage = page.coerceIn(0, VALUE_PAGES - 1)) }

    fun onChooseCompanion(id: CharacterId) = _uiState.update { it.copy(characterId = id) }

    fun onSkipTour() {
        if (_uiState.value.step == OnboardingStep.VALUES) go(OnboardingStep.NAME)
    }

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name.take(MAX_NAME_LENGTH)) }

    fun onGenderSelect(gender: Gender) = _uiState.update { it.copy(gender = gender) }

    fun onWeightChange(weightKg: Double) = _uiState.update { it.copy(weightKg = weightKg.coerceIn(MIN_KG, MAX_KG)) }

    fun onWeightUnitChange(unit: WeightUnit) = _uiState.update { it.copy(weightUnit = unit) }

    fun onActivitySelect(level: ActivityLevel) = _uiState.update { it.copy(activityLevel = level) }

    fun onClimateSelect(climate: Climate) = _uiState.update { it.copy(climate = climate) }

    fun onVolumeUnitChange(unit: VolumeUnit) = _uiState.update { it.copy(volumeUnit = unit) }

    /** A manual goal typed on the reveal screen; null or zero goes back to the calculated one. */
    fun onGoalOverride(goal: Milliliters?) =
        _uiState.update { it.copy(goalOverride = goal?.takeIf { g -> g.value > 0.0 }) }

    fun onNotificationsAsked() = _uiState.update { it.copy(notificationsAsked = true) }

    private fun startCalculating() {
        go(OnboardingStep.CALCULATING)
        calculationJob?.cancel()
        calculationJob = viewModelScope.launch {
            val goal = CompleteOnboardingUseCase.previewGoal(_uiState.value.answers(), profiles.get())
            _uiState.update { it.copy(goal = goal, checksDone = 0) }
            repeat(CALCULATION_CHECKS) {
                delay(CHECK_MILLIS)
                _uiState.update { it.copy(checksDone = it.checksDone + 1) }
            }
            delay(REVEAL_PAUSE_MILLIS)
            go(OnboardingStep.GOAL)
        }
    }

    private fun finish() {
        if (_uiState.value.completing) return
        _uiState.update { it.copy(completing = true) }
        viewModelScope.launch {
            runCatching { completeOnboarding(_uiState.value.answers()) }
                .onSuccess { _uiState.update { it.copy(completing = false, finished = true) } }
                .onFailure { _uiState.update { it.copy(completing = false) } }
        }
    }

    private fun go(step: OnboardingStep, forward: Boolean = true) =
        _uiState.update { it.copy(step = step, forward = forward) }

    companion object {
        const val CHECK_MILLIS = 400L
        const val REVEAL_PAUSE_MILLIS = 250L
        const val MIN_KG = 30.0
        const val MAX_KG = 200.0
    }
}
