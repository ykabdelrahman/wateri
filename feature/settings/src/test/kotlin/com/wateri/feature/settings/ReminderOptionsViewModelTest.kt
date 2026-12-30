package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.feature.settings.reminders.RemindersViewModel
import java.time.Clock
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

/** Reminder options: the summary's own time and "Re-arm reminders now" reporting only when it is done. */
@OptIn(ExperimentalCoroutinesApi::class)
class ReminderOptionsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-10-21T09:00:00Z"), ZoneOffset.UTC)
    private val reminders = FakeReminderRepository()
    private val scheduler = FakeReminderScheduler()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): RemindersViewModel {
        val vm = RemindersViewModel(reminders, FakeProfileRepository(), FakeSettingsRepository(), scheduler, clock)
        vm.uiState.launchIn(backgroundScope)
        advanceUntilIdle()
        return vm
    }

    @Test
    fun `the summary follows the end until a time is picked`() = runTest(dispatcher) {
        val vm = viewModel()
        assertThat(vm.uiState.value.settings.summaryTime).isNull()
        assertThat(vm.uiState.value.settings.summaryAt).isEqualTo(vm.uiState.value.settings.end)

        vm.setSummaryTime(LocalTime.of(21, 30))
        advanceUntilIdle()

        assertThat(reminders.settings.value.summaryTime).isEqualTo(LocalTime.of(21, 30))
        assertThat(vm.uiState.value.settings.summaryAt).isEqualTo(LocalTime.of(21, 30))
        assertThat(scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `re-arm reports success only after the reschedule ran`() = runTest(dispatcher) {
        val vm = viewModel()
        var result: Boolean? = null

        vm.rescheduleNow { result = it }
        assertThat(result).isNull()
        advanceUntilIdle()

        assertThat(result).isTrue()
        assertThat(scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `re-arm reports a failed reschedule instead of throwing`() = runTest(dispatcher) {
        val vm = viewModel()
        scheduler.failure = IllegalStateException("alarm manager gone")
        var result: Boolean? = null

        vm.rescheduleNow { result = it }
        advanceUntilIdle()

        assertThat(result).isFalse()
    }
}
