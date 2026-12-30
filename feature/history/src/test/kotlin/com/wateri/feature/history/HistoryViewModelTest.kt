package com.wateri.feature.history

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.usecase.ObserveHistoryUseCase
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.unit.Milliliters
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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
class HistoryViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    // Wednesday 21 Oct 2026, noon UTC; weeks start on Sunday (AppSettings default) → week of Oct 18–24.
    private val clock = Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), ZoneOffset.UTC)
    private val logs = FakeDrinkLogRepository(
        listOf(
            log(1, "2026-10-21T08:30:00Z", 500.0),
            log(2, "2026-10-21T10:15:00Z", 300.0, type = COFFEE),
            log(3, "2026-10-21T11:40:00Z", 1_300.0),
            log(4, "2026-10-20T09:00:00Z", 2_000.0),
            log(5, "2026-10-19T09:00:00Z", 800.0),
            log(6, "2026-10-14T09:00:00Z", 2_500.0),
            log(7, "2026-09-30T09:00:00Z", 1_000.0),
            log(8, "2026-10-21T09:00:00Z", 900.0, archived = true),
        ),
    )
    private val profiles = FakeProfileRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** The day ticker never goes idle with a fixed clock, so step time instead of advanceUntilIdle. */
    private fun TestScope.settle() {
        advanceTimeBy(50)
        runCurrent()
    }

    private fun TestScope.viewModel(firstUseAt: Instant? = FIRST_USE): HistoryViewModel {
        val vm = HistoryViewModel(
            ObserveHistoryUseCase(logs, profiles, clock),
            profiles,
            FakeSettingsRepository(AppSettings(firstUseAt = firstUseAt)),
            FakeDrinkTypeRepository(),
            clock,
            TestDispatchers(dispatcher),
        )
        backgroundScope.launch { vm.uiState.collect {} }
        settle()
        return vm
    }

    @Test
    fun `day tab shows today's hourly bars, running total and newest-first logs`() = runTest(dispatcher) {
        val state = viewModel().uiState.value

        assertThat(state.period).isEqualTo(HistoryPeriod.DAY)
        assertThat(state.from).isEqualTo(LocalDate.of(2026, 10, 21))
        assertThat(state.isCurrentPeriod).isTrue()
        assertThat(state.chart.points).hasSize(24)
        assertThat(state.chart.points.filter { it.value.value > 0 }.map { it.hour to it.value.value })
            .containsExactly(8 to 500.0, 10 to 300.0, 11 to 1_300.0).inOrder()
        assertThat(state.chart.runningTotal).hasSize(13)
        assertThat(state.chart.runningTotal.last()).isEqualTo(Milliliters(2_100.0))
        assertThat(state.chart.points[13].isFuture).isTrue()
        assertThat(state.stats.total).isEqualTo(Milliliters(2_100.0))
        assertThat(state.logs.map { it.id }).containsExactly(3L, 2L, 1L).inOrder()
        assertThat(state.logs.first().percentOfGoal).isWithin(1e-9).of(0.65)
        assertThat(state.logs[1].name).isEqualTo("Coffee")
    }

    @Test
    fun `drink filter narrows totals and logs but goal days still count every drink`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onFilterSelected(COFFEE)
        settle()
        var state = vm.uiState.value
        assertThat(state.stats.total).isEqualTo(Milliliters(300.0))
        assertThat(state.logs.map { it.id }).containsExactly(2L)
        assertThat(state.selectedFilter?.name).isEqualTo("Coffee")
        assertThat(state.filterOptions.map { it.name }).containsExactly("Water", "Coffee").inOrder()

        vm.onPeriodSelected(HistoryPeriod.WEEK)
        settle()
        state = vm.uiState.value
        assertThat(state.stats.total).isEqualTo(Milliliters(300.0))
        assertThat(state.stats.goalDays).isEqualTo(2)

        vm.onFilterSelected(null)
        settle()
        assertThat(vm.uiState.value.stats.total).isEqualTo(Milliliters(4_900.0))
    }

    @Test
    fun `week tab aggregates per day with average over elapsed days, goal days and streak`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onPeriodSelected(HistoryPeriod.WEEK)
        settle()
        val state = vm.uiState.value

        assertThat(state.from).isEqualTo(LocalDate.of(2026, 10, 18))
        assertThat(state.to).isEqualTo(LocalDate.of(2026, 10, 24))
        assertThat(state.chart.points.map { it.value.value })
            .containsExactly(0.0, 800.0, 2_000.0, 2_100.0, 0.0, 0.0, 0.0).inOrder()
        assertThat(state.chart.points.map { it.isFuture })
            .containsExactly(false, false, false, false, true, true, true).inOrder()
        assertThat(state.chart.goal).isEqualTo(GOAL)
        assertThat(state.stats.average).isEqualTo(Milliliters(4_900.0 / 4))
        assertThat(state.stats.goalDays).isEqualTo(2)
        assertThat(state.stats.elapsedDays).isEqualTo(4)
        assertThat(state.stats.bestStreak).isEqualTo(2)
        assertThat(state.slices.map { it.name }).containsExactly("Water", "Coffee").inOrder()
    }

    @Test
    fun `previous and next step whole periods and never pass today`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onPeriodSelected(HistoryPeriod.WEEK)
        vm.onNext()
        settle()
        assertThat(vm.uiState.value.from).isEqualTo(LocalDate.of(2026, 10, 18))

        vm.onPrevious()
        settle()
        var state = vm.uiState.value
        assertThat(state.from).isEqualTo(LocalDate.of(2026, 10, 11))
        assertThat(state.isCurrentPeriod).isFalse()
        assertThat(state.stats.total).isEqualTo(Milliliters(2_500.0))

        vm.onNext()
        settle()
        state = vm.uiState.value
        assertThat(state.from).isEqualTo(LocalDate.of(2026, 10, 18))
        assertThat(state.isCurrentPeriod).isTrue()

        vm.onPeriodSelected(HistoryPeriod.MONTH)
        vm.onPrevious()
        vm.onPrevious()
        vm.onShowCurrent()
        settle()
        assertThat(vm.uiState.value.from).isEqualTo(LocalDate.of(2026, 10, 1))
    }

    @Test
    fun `month and year tabs`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onPeriodSelected(HistoryPeriod.MONTH)
        vm.onPrevious()
        settle()
        var state = vm.uiState.value
        assertThat(state.from).isEqualTo(LocalDate.of(2026, 9, 1))
        assertThat(state.chart.points).hasSize(30)
        assertThat(state.chart.points.last().value).isEqualTo(Milliliters(1_000.0))

        vm.onPeriodSelected(HistoryPeriod.YEAR)
        vm.onShowCurrent()
        settle()
        state = vm.uiState.value
        assertThat(state.chart.points).hasSize(12)
        assertThat(state.chart.points[9].value.value).isWithin(1e-6).of(7_400.0 / 21)
        assertThat(state.chart.points[8].value.value).isWithin(1e-6).of(1_000.0 / 30)
        assertThat(state.chart.points[10].isFuture).isTrue()
        assertThat(state.stats.total).isEqualTo(Milliliters(8_400.0))
    }

    @Test
    fun `month and year count days only from when tracking began`() = runTest(dispatcher) {
        // First use Oct 16, but an imported log on Oct 14 (and Sep 30) predates it: the earlier day wins.
        val vm = viewModel(firstUseAt = Instant.parse("2026-10-16T09:00:00Z"))
        vm.onPeriodSelected(HistoryPeriod.MONTH)
        settle()
        var state = vm.uiState.value
        assertThat(state.chart.points).hasSize(31)
        assertThat(state.stats.elapsedDays).isEqualTo(8)
        assertThat(state.stats.goalDays).isEqualTo(3)
        assertThat(state.stats.average).isEqualTo(Milliliters(7_400.0 / 8))

        vm.onPeriodSelected(HistoryPeriod.YEAR)
        settle()
        state = vm.uiState.value
        assertThat(state.chart.points).hasSize(12)
        assertThat(state.stats.elapsedDays).isEqualTo(22)
        assertThat(state.chart.points[8].value).isEqualTo(Milliliters(1_000.0))
        assertThat(state.chart.points[7].isFuture).isFalse()
        assertThat(state.chart.points[7].value).isEqualTo(Milliliters.ZERO)
    }

    private companion object {
        val FIRST_USE: Instant = Instant.parse("2026-09-01T08:00:00Z")
    }
}
