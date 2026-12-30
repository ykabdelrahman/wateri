package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.unit.WeightUnit
import com.wateri.core.model.unit.ml
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GoalHistoryAndFirstUseTest {
    private val f = UseCaseFixture()
    private val answers =
        OnboardingAnswers("Sam", Gender.FEMALE, 60.0, WeightUnit.KG, ActivityLevel.LIGHT, Climate.COLD)

    @Test
    fun `logging snapshots the current goal`() = runTest {
        val first = f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[0]))
        f.profiles.update { it.copy(goal = 3_000.ml, goalIsManual = true) }
        val second = f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[0]))
        assertThat(first.log.goalAtLog).isEqualTo(2_000.ml)
        assertThat(second.log.goalAtLog).isEqualTo(3_000.ml)
        assertThat(f.logs.rows.value.map { it.goalAtLog }).containsExactly(2_000.ml, 3_000.ml)
    }

    @Test
    fun `history measures past days against their recorded goal`() = runTest {
        f.logs.insert(drinkLog(volume = 1_500.0, at = instantAt("2026-10-20T09:00"), goal = 1_500.0))
        val day = ObserveHistoryUseCase(f.logs, f.profiles, f.clock)(LocalDate.of(2026, 10, 20)).first().days.single()
        assertThat(day.goal).isEqualTo(1_500.ml)
        assertThat(day.isGoalReached).isTrue()
    }

    @Test
    fun `onboarding records first use once`() = runTest {
        val onboarding = CompleteOnboardingUseCase(f.profiles, f.settings, f.scheduler, f.clock)
        onboarding(answers)
        val recorded = f.settings.state.value.firstUseAt
        assertThat(recorded).isEqualTo(f.clock.now)
        f.clock.now = instantAt("2027-01-01T10:00")
        onboarding(answers)
        assertThat(f.settings.state.value.firstUseAt).isEqualTo(recorded)
    }

    @Test
    fun `record first use is idempotent`() = runTest {
        val record = RecordFirstUseUseCase(f.settings, f.clock)
        val first = record()
        f.clock.now = instantAt("2027-01-01T10:00")
        assertThat(record()).isEqualTo(first)
    }

    @Test
    fun `anniversaries count from firstUseAt before the oldest log`() = runTest {
        f.settings.update { it.copy(firstUseAt = instantAt("2025-10-21T09:00")) }
        f.logs.insert(drinkLog(volume = 100.0, at = instantAt("2026-10-21T09:00")))
        assertThat(f.evaluateAchievements()).contains(AchievementId.ANNIVERSARY_1)
    }
}
