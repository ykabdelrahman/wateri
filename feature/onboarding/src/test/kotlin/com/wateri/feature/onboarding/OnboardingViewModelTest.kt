package com.wateri.feature.onboarding

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.usecase.CompleteOnboardingUseCase
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val profiles = FakeProfileRepository()
    private val settings = FakeSettingsRepository()
    private val scheduler = FakeReminderScheduler()
    private val clock = Clock.fixed(Instant.parse("2026-10-21T08:00:00Z"), ZoneOffset.UTC)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() =
        OnboardingViewModel(profiles, CompleteOnboardingUseCase(profiles, settings, scheduler, clock))

    @Test
    fun `welcome is interactive immediately and stays put until the user continues`() = runTest(dispatcher) {
        val vm = viewModel()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.WELCOME)
        assertThat(vm.uiState.value.canContinue).isTrue()
        advanceUntilIdle()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.WELCOME)
        vm.onContinue()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.VALUES)
        assertThat(vm.onBack()).isTrue()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.WELCOME)
    }

    @Test
    fun `continue walks the value carousel before asking the name`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onContinue()
        repeat(OnboardingUiState.VALUE_PAGES - 1) { vm.onContinue() }
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.VALUES)
        assertThat(vm.uiState.value.valuePage).isEqualTo(OnboardingUiState.VALUE_PAGES - 1)
        vm.onContinue()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.NAME)
    }

    @Test
    fun `skipping the tour keeps the chosen companion through saving the profile`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onContinue()
        val companion = CharacterId("female1")
        vm.onChooseCompanion(companion)
        vm.onSkipTour()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.NAME)
        vm.onBack()
        assertThat(vm.uiState.value.characterId).isEqualTo(companion)
        vm.onSkipTour()
        vm.onContinue()
        vm.onGenderSelect(Gender.MALE)
        vm.onContinue()
        vm.onContinue()
        vm.onActivitySelect(ActivityLevel.SEDENTARY)
        vm.onContinue()
        vm.onClimateSelect(Climate.TEMPERATE)
        vm.onContinue()
        advanceUntilIdle()
        vm.onContinue()
        vm.onContinue()
        advanceUntilIdle()
        assertThat(vm.uiState.value.finished).isTrue()
        assertThat(profiles.get().characterId).isEqualTo(companion)
    }

    @Test
    fun `gender and activity must be chosen before continuing`() = runTest(dispatcher) {
        val vm = viewModel()
        repeat(1 + OnboardingUiState.VALUE_PAGES + 1) { vm.onContinue() }
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.GENDER)
        vm.onContinue()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.GENDER)
        vm.onGenderSelect(Gender.FEMALE)
        vm.onContinue()
        vm.onContinue()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.ACTIVITY)
        vm.onContinue()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.ACTIVITY)
    }

    @Test
    fun `back goes to the previous step and slides backwards`() = runTest(dispatcher) {
        val vm = viewModel()
        repeat(1 + OnboardingUiState.VALUE_PAGES + 1) { vm.onContinue() }
        assertThat(vm.onBack()).isTrue()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.NAME)
        assertThat(vm.uiState.value.forward).isFalse()
    }

    @Test
    fun `back on welcome is not handled`() = runTest(dispatcher) {
        val vm = viewModel()
        assertThat(vm.onBack()).isFalse()
    }

    @Test
    fun `weight is clamped and stored in kilograms`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onWeightUnitChange(WeightUnit.LB)
        vm.onWeightChange(500.0)
        assertThat(vm.uiState.value.weightKg).isEqualTo(OnboardingViewModel.MAX_KG)
    }

    @Test
    fun `calculating runs the checklist then reveals the previewed goal`() = runTest(dispatcher) {
        val vm = answeredUpToClimate()
        vm.onContinue()
        runCurrent()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.CALCULATING)
        advanceTimeBy(OnboardingViewModel.CHECK_MILLIS * 3 + OnboardingViewModel.REVEAL_PAUSE_MILLIS + 1)
        runCurrent()
        val state = vm.uiState.value
        assertThat(state.checksDone).isEqualTo(OnboardingUiState.CALCULATION_CHECKS)
        assertThat(state.step).isEqualTo(OnboardingStep.GOAL)
        val expected = CompleteOnboardingUseCase.previewGoal(state.answers(), profiles.get())
        assertThat(state.goal).isEqualTo(expected)
        assertThat(state.goal.value).isGreaterThan(0.0)
    }

    @Test
    fun `finishing saves the profile, marks onboarding done and arms reminders`() = runTest(dispatcher) {
        val vm = answeredUpToClimate()
        vm.onContinue()
        advanceUntilIdle()
        vm.onVolumeUnitChange(VolumeUnit.US_OZ)
        vm.onGoalOverride(Milliliters(3_000.0))
        vm.onContinue()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.PERMISSIONS)
        vm.onNotificationsAsked()
        vm.onContinue()
        advanceUntilIdle()
        assertThat(vm.uiState.value.finished).isTrue()
        val profile = profiles.get()
        assertThat(profile.name).isEqualTo("Omar")
        assertThat(profile.gender).isEqualTo(Gender.FEMALE)
        assertThat(profile.activityLevel).isEqualTo(ActivityLevel.VERY_ACTIVE)
        assertThat(profile.climate).isEqualTo(Climate.HOT)
        assertThat(profile.volumeUnit).isEqualTo(VolumeUnit.US_OZ)
        assertThat(profile.goal).isEqualTo(Milliliters(3_000.0))
        assertThat(profile.goalIsManual).isTrue()
        assertThat(settings.state.value.onboardingCompleted).isTrue()
        assertThat(scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `back from the goal returns to climate`() = runTest(dispatcher) {
        val vm = answeredUpToClimate()
        vm.onContinue()
        advanceUntilIdle()
        vm.onBack()
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.CLIMATE)
    }

    private fun answeredUpToClimate(): OnboardingViewModel {
        val vm = viewModel()
        repeat(1 + OnboardingUiState.VALUE_PAGES) { vm.onContinue() }
        vm.onNameChange("  Omar  ")
        vm.onContinue()
        vm.onGenderSelect(Gender.FEMALE)
        vm.onContinue()
        vm.onWeightChange(62.5)
        vm.onContinue()
        vm.onActivitySelect(ActivityLevel.VERY_ACTIVE)
        vm.onContinue()
        vm.onClimateSelect(Climate.HOT)
        assertThat(vm.uiState.value.step).isEqualTo(OnboardingStep.CLIMATE)
        return vm
    }
}
