package com.wateri.feature.history

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.history.alllogs.AllLogsViewModel
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AllLogsViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), ZoneOffset.UTC)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `groups by app day newest first and respects the day start`() = runTest(dispatcher) {
        val logs = FakeDrinkLogRepository(
            listOf(
                log(1, "2026-10-20T09:00:00Z", 500.0),
                log(2, "2026-10-21T02:30:00Z", 250.0),
                log(3, "2026-10-21T08:00:00Z", 1_000.0, type = COFFEE),
                log(4, "2026-10-21T09:00:00Z", 400.0, archived = true),
            ),
        )
        val profiles = FakeProfileRepository().apply { state.value = state.value.copy(dayStartAt = LocalTime.of(3, 0)) }
        val vm = AllLogsViewModel(logs, profiles, FakeDrinkTypeRepository(), clock, TestDispatchers(dispatcher))
        backgroundScope.launch { vm.uiState.collect {} }

        val state = vm.uiState.value
        assertThat(state.today).isEqualTo(LocalDate.of(2026, 10, 21))
        assertThat(state.days.map { it.date })
            .containsExactly(LocalDate.of(2026, 10, 21), LocalDate.of(2026, 10, 20)).inOrder()
        assertThat(state.days[0].logs.map { it.id }).containsExactly(3L)
        assertThat(state.days[0].logs.single().name).isEqualTo("Coffee")
        assertThat(state.days[1].logs.map { it.id }).containsExactly(2L, 1L).inOrder()
        assertThat(state.days[1].total).isEqualTo(Milliliters(750.0))
        assertThat(state.days[1].logs.last().percentOfGoal).isWithin(1e-9).of(0.25)
    }
}
