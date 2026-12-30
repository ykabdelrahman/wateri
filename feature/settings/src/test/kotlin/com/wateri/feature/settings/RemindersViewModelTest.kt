package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.model.reminder.ReminderType
import com.wateri.feature.settings.reminders.RemindersViewModel
import java.time.Clock
import java.time.DayOfWeek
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

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-10-21T09:00:00Z"), ZoneOffset.UTC)
    private val reminders = FakeReminderRepository()
    private val profiles = FakeProfileRepository()
    private val scheduler = FakeReminderScheduler()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): RemindersViewModel {
        val vm = RemindersViewModel(reminders, profiles, FakeSettingsRepository(), scheduler, clock)
        vm.uiState.launchIn(backgroundScope)
        advanceUntilIdle()
        return vm
    }

    @Test
    fun `switching the type persists it and re-arms the alarms`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.setType(ReminderType.INTERVAL)
        advanceUntilIdle()

        assertThat(reminders.settings.value.type).isEqualTo(ReminderType.INTERVAL)
        assertThat(vm.uiState.value.settings.type).isEqualTo(ReminderType.INTERVAL)
        assertThat(scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `changing the alarm clock mode persists it and re-arms the alarms`() = runTest(dispatcher) {
        val vm = viewModel()
        assertThat(vm.uiState.value.settings.alarmClockMode).isEqualTo(AlarmClockMode.AUTO)

        vm.setAlarmClockMode(AlarmClockMode.ALWAYS)
        advanceUntilIdle()

        assertThat(reminders.settings.value.alarmClockMode).isEqualTo(AlarmClockMode.ALWAYS)
        assertThat(scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `picking a sound and the vibrate toggle persist and re-arm the alarms`() = runTest(dispatcher) {
        val vm = viewModel()
        assertThat(vm.uiState.value.settings.sound).isEqualTo(ReminderSound.DROPLET)

        vm.setSound(ReminderSound.GLASS_BELL)
        vm.setVibrate(false)
        advanceUntilIdle()

        assertThat(reminders.settings.value.sound).isEqualTo(ReminderSound.GLASS_BELL)
        assertThat(reminders.settings.value.vibrate).isFalse()
        assertThat(scheduler.rescheduleCount).isEqualTo(2)
    }

    @Test
    fun `defaults split into 16 default slots and no custom ones`() = runTest(dispatcher) {
        val state = viewModel().uiState.value

        assertThat(state.defaultReminders).hasSize(16)
        assertThat(state.customReminders).isEmpty()
        assertThat(state.defaultReminders.map { it.timeOfDay }).isInOrder()
    }

    @Test
    fun `adding and deleting a custom reminder reschedules each time`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.addCustomReminder(LocalTime.of(10, 15))
        advanceUntilIdle()
        val added = vm.uiState.value.customReminders.single()
        assertThat(added.timeOfDay).isEqualTo(LocalTime.of(10, 15))
        assertThat(added.isEnabled).isTrue()

        vm.deleteReminder(added)
        advanceUntilIdle()
        assertThat(vm.uiState.value.customReminders).isEmpty()
        assertThat(scheduler.rescheduleCount).isEqualTo(2)
    }

    @Test
    fun `adding an existing time switches that slot on instead of duplicating it`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.addCustomReminder(LocalTime.of(20, 0))
        advanceUntilIdle()

        val state = vm.uiState.value
        assertThat(state.customReminders).isEmpty()
        assertThat(state.defaultReminders.single { it.timeOfDay == LocalTime.of(20, 0) }.isEnabled).isTrue()
    }

    @Test
    fun `default slots are never deleted`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.deleteReminder(vm.uiState.value.defaultReminders.first())
        advanceUntilIdle()

        assertThat(vm.uiState.value.defaultReminders).hasSize(16)
    }

    @Test
    fun `snooze toggles off to null and back on to the last minutes`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.setSnoozeMinutes(45)
        advanceUntilIdle()
        vm.setSnoozeEnabled(false)
        advanceUntilIdle()
        assertThat(reminders.settings.value.snoozeAfterLogMinutes).isNull()
        assertThat(vm.uiState.value.snoozeMinutes).isEqualTo(30)

        vm.setSnoozeEnabled(true)
        advanceUntilIdle()
        assertThat(reminders.settings.value.snoozeAfterLogMinutes).isEqualTo(30)
    }

    @Test
    fun `snooze accepts only the offered options`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.setSnoozeMinutes(20)
        vm.setSnoozeMinutes(90)
        advanceUntilIdle()

        assertThat(RemindersViewModel.SNOOZE_OPTIONS).containsExactly(15, 30, 45, 60, 90).inOrder()
        assertThat(reminders.settings.value.snoozeAfterLogMinutes).isEqualTo(90)
        assertThat(scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `week days toggle in and out`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.toggleWeekDay(DayOfWeek.SATURDAY)
        advanceUntilIdle()
        assertThat(reminders.settings.value.weekDays).doesNotContain(DayOfWeek.SATURDAY)

        vm.toggleWeekDay(DayOfWeek.SATURDAY)
        advanceUntilIdle()
        assertThat(reminders.settings.value.weekDays).hasSize(7)

        vm.setWeekDays(setOf(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY))
        advanceUntilIdle()
        assertThat(reminders.settings.value.weekDays).containsExactly(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY)
    }

    @Test
    fun `water level preview has eight rising checkpoints of the goal`() = runTest(dispatcher) {
        val state = viewModel().uiState.value

        assertThat(state.waterLevelPlan.map { it.percent }).containsExactly(15, 30, 40, 50, 60, 75, 90, 100).inOrder()
        assertThat(state.waterLevelPlan.first().time).isEqualTo(LocalTime.of(8, 0))
        assertThat(state.waterLevelPlan.last().amount).isEqualTo(state.goal)
    }

    @Test
    fun `interval preview counts the slots of the window`() = runTest(dispatcher) {
        val vm = viewModel()
        // 08:00–19:00 every 60 min = 12 slots.
        assertThat(vm.uiState.value.intervalCount).isEqualTo(12)

        vm.setInterval(30)
        advanceUntilIdle()
        assertThat(vm.uiState.value.intervalCount).isEqualTo(23)
    }

    @Test
    fun `custom messages are added, toggled and deleted`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.addMessage("  #name,   drink up!  ")
        advanceUntilIdle()
        val added = vm.uiState.value.settings.messages.last()
        assertThat(added.text).isEqualTo("#name, drink up!")
        assertThat(added.isCustom).isTrue()

        vm.toggleMessage(added.id)
        advanceUntilIdle()
        assertThat(vm.uiState.value.settings.messages.last().isActive).isFalse()

        vm.deleteMessage(added.id)
        vm.deleteMessage(1)
        advanceUntilIdle()
        assertThat(vm.uiState.value.settings.messages.map { it.id }).containsExactly(1L, 2L, 3L, 4L)
    }
}
