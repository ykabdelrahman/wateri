package com.wateri.feature.achievements

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.usecase.EvaluateAchievementsUseCase
import com.wateri.core.domain.usecase.MarkProgressSharedUseCase
import com.wateri.core.domain.usecase.ObserveTodayProgressUseCase
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLog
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
class AchievementsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), ZoneOffset.UTC)
    private val profiles = FakeProfileRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.settle() {
        advanceTimeBy(50)
        runCurrent()
    }

    private fun TestScope.viewModel(
        logs: List<DrinkLog> = emptyList(),
        stored: List<Achievement> = emptyList(),
    ): AchievementsViewModel {
        val logRepo = FakeDrinkLogRepository(logs)
        val evaluate = EvaluateAchievementsUseCase(
            logRepo,
            profiles,
            FakeCupRepository(),
            FakeSettingsRepository(),
            FakeAchievementRepository(stored).also { achievements = it },
            clock,
        )
        val vm = AchievementsViewModel(
            achievements,
            ObserveTodayProgressUseCase(logRepo, profiles, clock),
            profiles,
            evaluate,
            MarkProgressSharedUseCase(evaluate),
            clock,
            TestDispatchers(dispatcher),
        )
        // Nothing is claimed (no "0 of 29", no empty list) before the first read.
        assertThat(vm.uiState.value.isLoading).isTrue()
        backgroundScope.launch { vm.uiState.collect {} }
        settle()
        return vm
    }

    private lateinit var achievements: FakeAchievementRepository

    @Test
    fun `all tab lists every achievement in the four sections`() = runTest(dispatcher) {
        val state = viewModel().uiState.value

        assertThat(state.groups.map { it.section }).containsExactlyElementsIn(AchievementSection.entries).inOrder()
        assertThat(state.groups.map { it.badges.size }).containsExactly(1, 15, 11, 2).inOrder()
        assertThat(state.groups.flatMap { it.badges }.map { it.id }).containsExactlyElementsIn(AchievementId.entries)
        assertThat(state.isLoading).isFalse()
        assertThat(state.unlockedCount).isEqualTo(0)
    }

    @Test
    fun `opening the tab evaluates history so earned badges show with their date`() = runTest(dispatcher) {
        val vm =
            viewModel(
                logs = listOf(log(1, "2026-10-21T08:00:00Z", 500.0), log(2, "2026-10-21T09:00:00Z", 300.0, type = 7)),
            )
        val badges = vm.uiState.value.groups.flatMap { it.badges }.associateBy { it.id }

        assertThat(badges.getValue(AchievementId.FIRST_DRINK).unlockedOn).isEqualTo(LocalDate.of(2026, 10, 21))
        assertThat(badges.getValue(AchievementId.FIRST_DRINK).lit).isTrue()
        assertThat(badges.getValue(AchievementId.OTHER_DRINK).isUnlocked).isTrue()
        assertThat(badges.getValue(AchievementId.BARREL_1).progress).isGreaterThan(0f)
        assertThat(badges.getValue(AchievementId.BARREL_1).lit).isFalse()
        assertThat(vm.uiState.value.unlockedCount).isEqualTo(2)
    }

    @Test
    fun `daily goal shows today's progress and lights up only once today's goal is met`() = runTest(dispatcher) {
        var vm = viewModel(logs = listOf(log(1, "2026-10-21T08:00:00Z", 500.0)))
        var daily = vm.uiState.value.groups.first().badges.single()
        assertThat(daily.progress).isWithin(1e-6f).of(0.25f)
        assertThat(daily.lit).isFalse()
        assertThat(vm.uiState.value.today.total.value).isEqualTo(500.0)

        vm = viewModel(logs = listOf(log(1, "2026-10-21T08:00:00Z", 2_400.0)))
        daily = vm.uiState.value.groups.first().badges.single()
        assertThat(daily.progress).isEqualTo(1f)
        assertThat(daily.lit).isTrue()
    }

    @Test
    fun `achieved tab keeps only earned badges and drops empty sections`() = runTest(dispatcher) {
        val earned = Instant.parse("2026-10-01T10:00:00Z")
        val vm = viewModel(stored = listOf(Achievement(AchievementId.NEW_CUP, unlockedAt = earned, progress = 1f)))
        vm.onTabSelected(AchievementsTab.ACHIEVED)
        settle()

        val state = vm.uiState.value
        assertThat(state.tab).isEqualTo(AchievementsTab.ACHIEVED)
        assertThat(state.groups.map { it.section }).containsExactly(AchievementSection.EXPLORATION)
        assertThat(state.groups.single().badges.map { it.id }).containsExactly(AchievementId.NEW_CUP)
    }

    @Test
    fun `selecting a badge opens its sheet and sharing unlocks Progress Shared`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onBadgeSelected(AchievementId.PERFECT_WEEK)
        settle()
        assertThat(vm.uiState.value.selected?.id).isEqualTo(AchievementId.PERFECT_WEEK)

        vm.onSheetDismissed()
        settle()
        assertThat(vm.uiState.value.selected).isNull()

        vm.onShared()
        settle()
        val state = vm.uiState.value
        assertThat(state.selected?.id).isEqualTo(AchievementId.PROGRESS_SHARED)
        assertThat(state.selected?.isUnlocked).isTrue()
    }
}
