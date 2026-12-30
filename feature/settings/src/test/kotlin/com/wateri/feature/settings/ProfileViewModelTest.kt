package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.usecase.UpdateProfileUseCase
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.WeightUnit
import com.wateri.feature.settings.profile.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val profiles = FakeProfileRepository()
    private val scheduler = FakeReminderScheduler()
    private val vm by lazy { ProfileViewModel(profiles, UpdateProfileUseCase(profiles, scheduler)) }

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `a manual goal sticks until the suggestion is used again`() = runTest(dispatcher) {
        val suggested = profiles.state.value.goal
        vm.setManualGoal(Milliliters(3_000.0))
        advanceUntilIdle()
        assertThat(profiles.state.value.goal.value).isEqualTo(3_000.0)
        assertThat(profiles.state.value.goalIsManual).isTrue()

        vm.setActivity(ActivityLevel.VERY_ACTIVE)
        advanceUntilIdle()
        assertThat(profiles.state.value.goal.value).isEqualTo(3_000.0)

        vm.useSuggestedGoal()
        advanceUntilIdle()
        assertThat(profiles.state.value.goalIsManual).isFalse()
        assertThat(profiles.state.value.goal).isGreaterThan(suggested)
        assertThat(scheduler.rescheduleCount).isEqualTo(3)
    }

    @Test
    fun `implausible goals and weights are refused or clamped`() = runTest(dispatcher) {
        vm.setManualGoal(Milliliters(100.0))
        vm.setWeight(500.0, WeightUnit.LB)
        advanceUntilIdle()
        assertThat(profiles.state.value.goalIsManual).isFalse()
        assertThat(profiles.state.value.weightKg).isEqualTo(ProfileViewModel.MAX_KG)
        assertThat(profiles.state.value.weightUnit).isEqualTo(WeightUnit.LB)
    }

    @Test
    fun `names are trimmed and capped`() = runTest(dispatcher) {
        vm.setName("   " + "a".repeat(40))
        advanceUntilIdle()
        assertThat(profiles.state.value.name).hasLength(ProfileViewModel.MAX_NAME)
    }
}
