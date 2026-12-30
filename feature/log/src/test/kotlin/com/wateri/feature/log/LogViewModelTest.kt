package com.wateri.feature.log

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.component.NumberPadKey
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.usecase.ArchiveDrinkLogUseCase
import com.wateri.core.domain.usecase.EditDrinkLogUseCase
import com.wateri.core.domain.usecase.EvaluateAchievementsUseCase
import com.wateri.core.domain.usecase.LogDrinkRequest
import com.wateri.core.domain.usecase.LogDrinkUseCase
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.log.navigation.EditDrinkLogRoute
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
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
class LogViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), ZoneOffset.UTC)
    private val logs = FakeDrinkLogRepository()
    private val types = FakeDrinkTypeRepository(DrinkCatalog.all)
    private val profiles = FakeProfileRepository()
    private val scheduler = FakeReminderScheduler()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(editId: Long? = null): LogViewModel {
        val evaluate = EvaluateAchievementsUseCase(
            logs,
            profiles,
            FakeCupRepository(),
            FakeSettingsRepository(),
            FakeAchievementRepository(),
            clock,
        )
        val vm = LogViewModel(
            SavedStateHandle(if (editId == null) emptyMap() else mapOf(EditDrinkLogRoute.LOG_ID to editId)),
            types,
            logs,
            profiles,
            LogDrinkUseCase(logs, profiles, evaluate, scheduler, clock),
            EditDrinkLogUseCase(logs, types, evaluate, scheduler),
            ArchiveDrinkLogUseCase(logs, evaluate, scheduler),
            clock,
            names = { it },
        )
        vm.uiState.launchIn(backgroundScope)
        advanceUntilIdle()
        return vm
    }

    @Test
    fun `new log starts with water, a glass and now`() = runTest(dispatcher) {
        val state = viewModel().uiState.value
        assertThat(state.mode).isEqualTo(LogMode.NEW)
        assertThat(state.selected?.id).isEqualTo(DrinkCatalog.WATER_ID)
        assertThat(state.digits).isEqualTo("250")
        assertThat(state.date).isEqualTo(LocalDate.of(2026, 10, 21))
        assertThat(state.drinks).hasSize(DrinkCatalog.DEFAULT_ACTIVE_COUNT)
    }

    @Test
    fun `typing replaces a suggested or preset amount and backspace still edits it`() = runTest(dispatcher) {
        val vm = viewModel()
        listOf(3, 0, 0).forEach { vm.onKey(NumberPadKey.Digit(it)) }
        advanceUntilIdle()
        assertThat(vm.uiState.value.digits).isEqualTo("300")
        vm.onPreset(500)
        vm.onKey(NumberPadKey.Backspace)
        advanceUntilIdle()
        assertThat(vm.uiState.value.digits).isEqualTo("50")
        vm.onPreset(330)
        vm.onKey(NumberPadKey.Digit(2))
        advanceUntilIdle()
        assertThat(vm.uiState.value.digits).isEqualTo("2")
    }

    @Test
    fun `selecting a search result closes the keyboard view and restores the list`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onToggleSearch()
        vm.onQueryChange("coffee")
        advanceUntilIdle()
        vm.onSelect(vm.uiState.value.drinks.first())
        advanceUntilIdle()
        assertThat(vm.uiState.value.searchOpen).isFalse()
        assertThat(vm.uiState.value.query).isEmpty()
        assertThat(vm.uiState.value.drinks.size).isGreaterThan(1)
    }

    @Test
    fun `search filters the chips case-insensitively`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onToggleSearch()
        vm.onQueryChange("MILK")
        advanceUntilIdle()
        assertThat(vm.uiState.value.drinks.map { it.name }).containsExactly("Milk", "Skim Milk")
    }

    @Test
    fun `adding logs the chosen drink at now and reports unlocked achievements`() = runTest(dispatcher) {
        val vm = viewModel()
        val coffee = DrinkCatalog.byId(DrinkCatalog.COFFEE_ID)!!
        vm.onSelect(coffee)
        repeat(3) { vm.onKey(NumberPadKey.Backspace) }
        listOf(3, 0, 0).forEach { vm.onKey(NumberPadKey.Digit(it)) }
        advanceUntilIdle()
        vm.onSubmit()
        advanceUntilIdle()
        val log = logs.rows.value.single()
        assertThat(log.drinkTypeId).isEqualTo(coffee.id)
        assertThat(log.volume).isEqualTo(Milliliters(300.0))
        assertThat(log.hydrated.value).isWithin(1e-9).of(270.0)
        assertThat(log.loggedAt).isEqualTo(clock.instant())
        val outcome = vm.uiState.value.outcome as LogOutcome.Added
        assertThat(outcome.newAchievements).contains(AchievementId.FIRST_DRINK.name)
    }

    @Test
    fun `a drink with a factor below one shows what the amount counts as`() = runTest(dispatcher) {
        val vm = viewModel()
        assertThat(vm.uiState.value.countedAmount).isNull()
        vm.onSelect(DrinkCatalog.byId(DrinkCatalog.COFFEE_ID)!!)
        advanceUntilIdle()
        assertThat(vm.uiState.value.countedAmount!!.value).isWithin(1e-9).of(225.0)
        repeat(3) { vm.onKey(NumberPadKey.Backspace) }
        advanceUntilIdle()
        assertThat(vm.uiState.value.countedAmount).isNull()
    }

    @Test
    fun `editing keeps the log's own factor until the drink changes`() = runTest(dispatcher) {
        val water = DrinkCatalog.byId(DrinkCatalog.WATER_ID)!!
        val old = LogDrinkUseCaseDraft.from(water, 200.0, Instant.parse("2026-10-21T08:30:00Z"))
            .copy(hydrationFactor = HydrationFactor(1.2), hydrated = Milliliters(240.0))
        val vm = viewModel(editId = logs.insert(old))
        assertThat(vm.uiState.value.countedAmount!!.value).isWithin(1e-9).of(240.0)
        vm.onSelect(DrinkCatalog.byId(DrinkCatalog.TEA_ID)!!)
        advanceUntilIdle()
        val tea = DrinkCatalog.byId(DrinkCatalog.TEA_ID)!!.hydrationFactor
        assertThat(vm.uiState.value.factor).isEqualTo(tea)
    }

    @Test
    fun `an earlier time is used and a future time is clamped to now`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onTimeChange(LocalTime.of(9, 15))
        advanceUntilIdle()
        vm.onSubmit()
        advanceUntilIdle()
        assertThat(logs.rows.value.single().loggedAt).isEqualTo(Instant.parse("2026-10-21T09:15:00Z"))
        val later = viewModel()
        later.onTimeChange(LocalTime.of(23, 0))
        later.onDateChange(LocalDate.of(2026, 12, 1))
        advanceUntilIdle()
        assertThat(later.uiState.value.date).isEqualTo(LocalDate.of(2026, 10, 21))
        assertThat(later.uiState.value.time).isEqualTo(LocalTime.of(12, 0))
        later.onSubmit()
        advanceUntilIdle()
        assertThat(logs.rows.value.last().loggedAt).isEqualTo(clock.instant())
    }

    @Test
    fun `clearing the amount disables Add`() = runTest(dispatcher) {
        val vm = viewModel()
        repeat(3) { vm.onKey(NumberPadKey.Backspace) }
        advanceUntilIdle()
        assertThat(vm.uiState.value.canSubmit).isFalse()
    }

    @Test
    fun `ounce users type ounces`() = runTest(dispatcher) {
        profiles.state.value = profiles.state.value.copy(volumeUnit = VolumeUnit.US_OZ)
        val vm = viewModel()
        assertThat(vm.uiState.value.padUnit).isEqualTo(VolumeUnit.US_OZ)
        assertThat(vm.uiState.value.digits).isEqualTo("8")
    }

    @Test
    fun `edit loads, changes drink and amount, and re-plans reminders`() = runTest(dispatcher) {
        val water = DrinkCatalog.byId(DrinkCatalog.WATER_ID)!!
        val at = Instant.parse("2026-10-21T08:30:00Z")
        val id = logs.insert(LogDrinkUseCaseDraft.from(water, 500.0, at))
        val vm = viewModel(editId = id)
        val loaded = vm.uiState.value
        assertThat(loaded.mode).isEqualTo(LogMode.EDIT)
        assertThat(loaded.digits).isEqualTo("500")
        assertThat(loaded.time).isEqualTo(LocalTime.of(8, 30))
        vm.onSelect(DrinkCatalog.byId(DrinkCatalog.COFFEE_ID)!!)
        vm.onKey(NumberPadKey.Backspace)
        advanceUntilIdle()
        vm.onSubmit()
        advanceUntilIdle()
        val edited = logs.rows.value.single()
        assertThat(edited.volume).isEqualTo(Milliliters(50.0))
        assertThat(edited.hydrated.value).isWithin(1e-9).of(45.0)
        assertThat(edited.cupName).isEqualTo("Coffee")
        assertThat(edited.loggedAt).isEqualTo(at)
        assertThat(vm.uiState.value.outcome).isEqualTo(LogOutcome.Saved)
        assertThat(scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `delete archives the log`() = runTest(dispatcher) {
        val water = DrinkCatalog.byId(DrinkCatalog.WATER_ID)!!
        val id = logs.insert(LogDrinkUseCaseDraft.from(water, 250.0, Instant.parse("2026-10-21T08:30:00Z")))
        val vm = viewModel(editId = id)
        vm.onDelete()
        advanceUntilIdle()
        assertThat(logs.rows.value.single().isArchived).isTrue()
        assertThat(vm.uiState.value.outcome).isEqualTo(LogOutcome.Deleted)
    }

    @Test
    fun `editing a missing log shows not found`() = runTest(dispatcher) {
        assertThat(viewModel(editId = 99).uiState.value.notFound).isTrue()
    }
}

/** Builds a stored log the way LogDrinkUseCase would, without going through it. */
private object LogDrinkUseCaseDraft {
    fun from(type: com.wateri.core.model.drink.DrinkType, ml: Double, at: Instant) = LogDrinkRequest
        .fromDrinkType(type, Milliliters(ml), at)
        .let {
            com.wateri.core.model.drink.DrinkLog(
                id = 0,
                loggedAt = at,
                volume = it.volume,
                hydrated = it.volume * it.hydrationFactor.value,
                drinkTypeId = it.drinkTypeId,
                cupName = it.name,
                cupIcon = it.icon,
                cupColorHex = it.colorHex,
                hydrationFactor = it.hydrationFactor,
                source = it.source,
            )
        }
}
