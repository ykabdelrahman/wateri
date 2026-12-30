package com.wateri.feature.home

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.reminder.ReminderHealth
import com.wateri.core.domain.usecase.EvaluateAchievementsUseCase
import com.wateri.core.domain.usecase.LogDrinkUseCase
import com.wateri.core.domain.usecase.MarkProgressSharedUseCase
import com.wateri.core.domain.usecase.ObserveTodayProgressUseCase
import com.wateri.core.domain.usecase.UndoLastDrinkUseCase
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.home.banner.BannerDismissal
import com.wateri.feature.home.banner.ReminderBanner
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), ZoneOffset.UTC)
    private val logs = FakeDrinkLogRepository()
    private val profiles = FakeProfileRepository()
    private val settings = FakeSettingsRepository()
    private val cups = FakeCupRepository(DefaultCups.all)
    private val scheduler = FakeReminderScheduler()
    private val health = FakeReminderHealthSource()
    private val dismissals = FakeBannerDismissals()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** The day ticker never goes idle with a fixed clock, so step time instead of advanceUntilIdle. */
    private fun TestScope.settle() {
        advanceTimeBy(50)
        runCurrent()
    }

    private fun TestScope.viewModel(): HomeViewModel {
        val evaluate = EvaluateAchievementsUseCase(logs, profiles, cups, settings, FakeAchievementRepository(), clock)
        val vm = HomeViewModel(
            ObserveTodayProgressUseCase(logs, profiles, clock),
            settings,
            profiles,
            cups,
            LogDrinkUseCase(logs, profiles, evaluate, scheduler, clock),
            UndoLastDrinkUseCase(logs, profiles, scheduler, clock),
            MarkProgressSharedUseCase(evaluate),
            clock,
            health,
            dismissals,
            TestDispatchers(dispatcher),
        )
        assertThat(vm.uiState.value.loading).isTrue()
        vm.uiState.launchIn(backgroundScope)
        settle()
        return vm
    }

    @Test
    fun `starts empty with the profile goal and four cups`() = runTest(dispatcher) {
        val state = viewModel().uiState.value
        assertThat(state.loading).isFalse()
        assertThat(state.total).isEqualTo(Milliliters.ZERO)
        assertThat(state.goal).isEqualTo(profiles.state.value.goal)
        assertThat(state.cups).hasSize(4)
    }

    @Test
    fun `logging a cup raises the total, says so and celebrates the first drink`() = runTest(dispatcher) {
        val vm = viewModel()
        val cup = DefaultCups.all.first()
        vm.onLogCup(cup)
        settle()
        val state = vm.uiState.value
        assertThat(state.total).isEqualTo(cup.volume)
        assertThat(state.message).isEqualTo(HomeMessage.Logged(cup.name, cup.volume))
        assertThat(state.celebration).contains(AchievementId.FIRST_DRINK)
        vm.onMessageShown()
        repeat(state.celebration.size) { vm.onCelebrationDismissed() }
        settle()
        assertThat(vm.uiState.value.message).isNull()
        assertThat(vm.uiState.value.celebration).isEmpty()
    }

    @Test
    fun `undo removes the newest drink`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onLogCup(DefaultCups.all[0])
        settle()
        vm.onLogCup(DefaultCups.all[3])
        settle()
        vm.onUndo()
        settle()
        val state = vm.uiState.value
        assertThat(state.total).isEqualTo(DefaultCups.all[0].volume)
        assertThat(state.message).isEqualTo(HomeMessage.Undone(DefaultCups.all[3].name, DefaultCups.all[3].volume))
    }

    @Test
    fun `undo on an empty day says there is nothing to undo`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onUndo()
        settle()
        assertThat(vm.uiState.value.message).isEqualTo(HomeMessage.NothingToUndo)
    }

    @Test
    fun `achievements handed over by other screens are celebrated`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onUnlockedElsewhere(listOf(AchievementId.OTHER_DRINK.name, "NOT_AN_ID"))
        settle()
        assertThat(vm.uiState.value.celebration).containsExactly(AchievementId.OTHER_DRINK)
    }

    @Test
    fun `a drink logged elsewhere shows the logged snackbar once`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onLoggedElsewhere(listOf("Tea", "180.0"))
        settle()
        assertThat(vm.uiState.value.message).isEqualTo(HomeMessage.Logged("Tea", Milliliters(180.0)))
        vm.onMessageShown()
        vm.onLoggedElsewhere(listOf("Coffee", "250.0", "225.0"))
        settle()
        assertThat(vm.uiState.value.message)
            .isEqualTo(HomeMessage.Logged("Coffee", Milliliters(250.0), Milliliters(225.0)))
        vm.onMessageShown()
        vm.onLoggedElsewhere(listOf("Tea", "not a number"))
        settle()
        assertThat(vm.uiState.value.message).isNull()
    }

    @Test
    fun `grid state carries all cups and today's logs`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onLogCup(DefaultCups.all[1])
        settle()
        val grid = vm.uiState.value.grid
        assertThat(grid.cups).hasSize(DefaultCups.all.size)
        assertThat(grid.logs.single().name).isEqualTo(DefaultCups.all[1].name)
    }

    @Test
    fun `no delay warning if the schedule or notifications are off`() = runTest(dispatcher) {
        val vm = viewModel()
        health.state.value = ReminderHealth(exactAlarmsAllowed = false, notificationsEnabled = false)
        settle()
        assertThat(vm.uiState.value.reminderBanner).isNull()
        health.remindersEnabled.value = false
        health.state.value = ReminderHealth(exactAlarmsAllowed = false)
        settle()
        assertThat(vm.uiState.value.reminderBanner).isNull()
        health.remindersEnabled.value = true
        settle()
        assertThat(vm.uiState.value.reminderBanner).isEqualTo(ReminderBanner(true, false))
    }

    @Test
    fun `late reminders show the banner until dismissed`() = runTest(dispatcher) {
        val vm = viewModel()
        assertThat(vm.uiState.value.reminderBanner).isNull()
        health.state.value = ReminderHealth(exactAlarmsAllowed = false)
        settle()
        assertThat(
            vm.uiState.value.reminderBanner,
        ).isEqualTo(ReminderBanner(exactAlarmsOff = true, batteryOptimised = false))
        vm.onDismissReminderBanner()
        settle()
        assertThat(vm.uiState.value.reminderBanner).isNull()
        assertThat(dismissals.reminderBannerDismissal.value).isEqualTo(BannerDismissal(clock.instant(), "exact"))
        health.state.value = ReminderHealth(exactAlarmsAllowed = false, batteryOptimisationIgnored = false)
        settle()
        assertThat(
            vm.uiState.value.reminderBanner,
        ).isEqualTo(ReminderBanner(exactAlarmsOff = true, batteryOptimised = true))
    }

    @Test
    fun `resuming or returning from a fix screen re-reads reminder health`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onRefreshReminderHealth()
        assertThat(health.refreshes).isEqualTo(1)
    }

    @Test
    fun `sharing unlocks Progress Shared`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onShared()
        settle()
        assertThat(vm.uiState.value.celebration).contains(AchievementId.PROGRESS_SHARED)
    }
}
