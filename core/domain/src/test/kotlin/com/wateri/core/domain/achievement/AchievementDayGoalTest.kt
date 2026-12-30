package com.wateri.core.domain.achievement

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.hydration.DayGoal
import com.wateri.core.domain.testing.TEST_ZONE
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.ml
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Test

class AchievementDayGoalTest {
    private val today = LocalDate.of(2026, 10, 21)

    private fun at(day: LocalDate, hour: Int) = day.atTime(hour, 0).atZone(TEST_ZONE).toInstant()

    private fun input(logs: List<com.wateri.core.model.drink.DrinkLog>, currentGoal: Double = 3_000.0) =
        AchievementInput(
            logs = logs,
            goal = Milliliters(currentGoal),
            today = today,
            dayStartAt = LocalTime.MIDNIGHT,
            zone = TEST_ZONE,
        )

    @Test
    fun `a day is goal met against the goal recorded on its logs`() {
        // 2,000 ml drunk while the goal was 2,000; the goal has since been raised to 3,000.
        val logs = listOf(drinkLog(volume = 2_000.0, at = at(today.minusDays(3), 10), goal = 2_000.0))
        assertThat(AchievementEvaluator.newlyUnlocked(input(logs))).contains(AchievementId.DAILY_GOAL)
    }

    @Test
    fun `days without a recorded goal use the current goal`() {
        val logs = listOf(drinkLog(volume = 2_000.0, at = at(today.minusDays(3), 10)))
        assertThat(AchievementEvaluator.newlyUnlocked(input(logs))).doesNotContain(AchievementId.DAILY_GOAL)
    }

    @Test
    fun `the latest recorded goal of the day wins`() {
        val day = today.minusDays(1)
        val logs = listOf(
            drinkLog(id = 1, volume = 1_500.0, at = at(day, 9), goal = 1_500.0),
            drinkLog(id = 2, volume = 500.0, at = at(day, 18), goal = 2_500.0),
        )
        assertThat(AchievementEvaluator.newlyUnlocked(input(logs))).doesNotContain(AchievementId.DAILY_GOAL)
        assertThat(DayGoal.of(logs, 9_999.ml)).isEqualTo(2_500.ml)
    }

    @Test
    fun `streaks follow each day's own goal`() {
        val logs = (0L until 7L).map { offset ->
            val goal = 1_000.0 + offset * 100
            drinkLog(id = offset + 1, volume = goal, at = at(today.minusDays(offset), 12), goal = goal)
        }
        assertThat(AchievementEvaluator.newlyUnlocked(input(logs))).contains(AchievementId.PERFECT_WEEK)
    }

    @Test
    fun `archived logs do not contribute their goal`() {
        val logs = listOf(
            drinkLog(id = 1, volume = 1_000.0, at = at(today, 9), goal = 1_000.0),
            drinkLog(id = 2, volume = 10.0, at = at(today, 20), goal = 5_000.0, archived = true),
        )
        assertThat(DayGoal.of(logs, 3_000.ml)).isEqualTo(1_000.ml)
    }

    @Test
    fun `one barrel is the original's 5504 ounces`() {
        assertThat(AchievementRules.BARREL_ML).isWithin(0.001).of(162_772.544)
    }
}
