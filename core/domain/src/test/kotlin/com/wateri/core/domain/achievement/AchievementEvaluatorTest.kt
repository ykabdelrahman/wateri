package com.wateri.core.domain.achievement

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.testing.TEST_ZONE
import com.wateri.core.domain.testing.cup
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.achievement.AchievementId.BARREL_1
import com.wateri.core.model.achievement.AchievementId.BARREL_5
import com.wateri.core.model.achievement.AchievementId.DAILY_GOAL
import com.wateri.core.model.achievement.AchievementId.FIRST_DRINK
import com.wateri.core.model.achievement.AchievementId.GOAL_DAYS_30
import com.wateri.core.model.achievement.AchievementId.HYDRATION_HABIT_EVOLVED
import com.wateri.core.model.achievement.AchievementId.NEW_CUP
import com.wateri.core.model.achievement.AchievementId.OTHER_DRINK
import com.wateri.core.model.achievement.AchievementId.OVERACHIEVER_LEVEL_1
import com.wateri.core.model.achievement.AchievementId.OVERACHIEVER_LEVEL_2
import com.wateri.core.model.achievement.AchievementId.PERFECT_WEEK
import com.wateri.core.model.achievement.AchievementId.PROGRESS_SHARED
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Test

class AchievementEvaluatorTest {
    private val today = LocalDate.of(2026, 10, 21)
    private val goal = 2_000.0

    private fun noon(day: LocalDate) = day.atTime(12, 0).atZone(TEST_ZONE).toInstant()

    /** One log per day for the [days] ending today, each worth [ml]. */
    private fun dailyLogs(days: Int, ml: Double = goal, endingOn: LocalDate = today): List<DrinkLog> =
        (0 until days).map { offset ->
            drinkLog(id = offset + 1L, volume = ml, at = noon(endingOn.minusDays(offset.toLong())))
        }

    private fun input(
        logs: List<DrinkLog> = emptyList(),
        firstUse: LocalDate? = null,
        cups: List<com.wateri.core.model.drink.Cup> = emptyList(),
        shared: Boolean = false,
        unlocked: Set<AchievementId> = emptySet(),
    ) = AchievementInput(
        logs = logs,
        goal = Milliliters(goal),
        today = today,
        dayStartAt = LocalTime.MIDNIGHT,
        zone = TEST_ZONE,
        cups = cups,
        firstUseDate = firstUse,
        progressShared = shared,
        alreadyUnlocked = unlocked,
    )

    private fun unlocked(input: AchievementInput) = AchievementEvaluator.newlyUnlocked(input)

    @Test
    fun `nothing is unlocked without data`() {
        assertThat(unlocked(input())).isEmpty()
    }

    @Test
    fun `first drink unlocks on the first log but daily goal needs the goal`() {
        val result = unlocked(input(listOf(drinkLog(volume = 250.0, at = noon(today)))))
        assertThat(result).containsExactly(FIRST_DRINK)
    }

    @Test
    fun `daily goal unlocks when one day reaches the goal`() {
        assertThat(unlocked(input(dailyLogs(1)))).containsAtLeast(FIRST_DRINK, DAILY_GOAL)
    }

    @Test
    fun `archived logs do not count`() {
        val logs = listOf(drinkLog(volume = goal, at = noon(today), archived = true))
        assertThat(unlocked(input(logs))).isEmpty()
    }

    @Test
    fun `perfect week needs seven consecutive goal days`() {
        assertThat(unlocked(input(dailyLogs(6)))).doesNotContain(PERFECT_WEEK)
        assertThat(unlocked(input(dailyLogs(7)))).contains(PERFECT_WEEK)
    }

    @Test
    fun `a gap breaks the streak`() {
        val logs = dailyLogs(3) + dailyLogs(4, endingOn = today.minusDays(4)).map { it.copy(id = it.id + 100) }
        assertThat(unlocked(input(logs))).doesNotContain(PERFECT_WEEK)
    }

    @Test
    fun `a streak in the past still unlocks`() {
        val logs = dailyLogs(7, endingOn = today.minusDays(40))
        assertThat(unlocked(input(logs))).contains(PERFECT_WEEK)
    }

    @Test
    fun `habit evolved needs 21 and goal days 30 needs 30`() {
        assertThat(unlocked(input(dailyLogs(20)))).doesNotContain(HYDRATION_HABIT_EVOLVED)
        assertThat(unlocked(input(dailyLogs(21)))).containsAtLeast(PERFECT_WEEK, HYDRATION_HABIT_EVOLVED)
        assertThat(unlocked(input(dailyLogs(29)))).doesNotContain(GOAL_DAYS_30)
        assertThat(unlocked(input(dailyLogs(30)))).contains(GOAL_DAYS_30)
    }

    @Test
    fun `goal days 60 90 120`() {
        val result = unlocked(input(dailyLogs(120, ml = goal)))
        assertThat(
            result,
        ).containsAtLeast(AchievementId.GOAL_DAYS_60, AchievementId.GOAL_DAYS_90, AchievementId.GOAL_DAYS_120)
        assertThat(unlocked(input(dailyLogs(89)))).doesNotContain(AchievementId.GOAL_DAYS_90)
    }

    @Test
    fun `overachiever needs 115 percent for 5 and 28 days`() {
        assertThat(unlocked(input(dailyLogs(5, ml = goal * 1.14)))).doesNotContain(OVERACHIEVER_LEVEL_1)
        assertThat(unlocked(input(dailyLogs(5, ml = goal * 1.15)))).contains(OVERACHIEVER_LEVEL_1)
        assertThat(unlocked(input(dailyLogs(27, ml = goal * 1.2)))).doesNotContain(OVERACHIEVER_LEVEL_2)
        assertThat(unlocked(input(dailyLogs(28, ml = goal * 1.2)))).contains(OVERACHIEVER_LEVEL_2)
    }

    @Test
    fun `barrels count total hydration against a US barrel`() {
        val almost = listOf(drinkLog(volume = AchievementRules.BARREL_ML - 1, at = noon(today)))
        assertThat(unlocked(input(almost))).doesNotContain(BARREL_1)
        val one = listOf(drinkLog(volume = AchievementRules.BARREL_ML, at = noon(today)))
        assertThat(unlocked(input(one))).contains(BARREL_1)
        val five = dailyLogs(5, ml = AchievementRules.BARREL_ML)
        assertThat(unlocked(input(five))).containsAtLeast(BARREL_1, BARREL_5)
        assertThat(unlocked(input(five))).doesNotContain(AchievementId.BARREL_10)
    }

    @Test
    fun `barrels use hydrated volume not raw volume`() {
        val coffee =
            listOf(drinkLog(volume = AchievementRules.BARREL_ML, factor = 0.9, drinkTypeId = 1, at = noon(today)))
        assertThat(unlocked(input(coffee))).doesNotContain(BARREL_1)
    }

    @Test
    fun `anniversaries count whole years from first use`() {
        val oneYear = input(dailyLogs(1, ml = 100.0), firstUse = today.minusYears(1))
        assertThat(unlocked(oneYear)).contains(AchievementId.ANNIVERSARY_1)
        assertThat(unlocked(oneYear)).doesNotContain(AchievementId.ANNIVERSARY_2)
        val almost = input(dailyLogs(1, ml = 100.0), firstUse = today.minusYears(1).plusDays(1))
        assertThat(unlocked(almost)).doesNotContain(AchievementId.ANNIVERSARY_1)
        val eleven = input(firstUse = today.minusYears(11))
        assertThat(unlocked(eleven)).containsAtLeastElementsIn(AchievementRules.ANNIVERSARY_YEARS.keys)
    }

    @Test
    fun `anniversary falls back to the oldest log`() {
        val logs = listOf(drinkLog(volume = 100.0, at = noon(today.minusYears(2))))
        assertThat(unlocked(input(logs))).containsAtLeast(AchievementId.ANNIVERSARY_1, AchievementId.ANNIVERSARY_2)
    }

    @Test
    fun `other drink needs a non water drink type`() {
        assertThat(unlocked(input(listOf(drinkLog(at = noon(today)))))).doesNotContain(OTHER_DRINK)
        val coffee = listOf(drinkLog(drinkTypeId = DrinkCatalog.COFFEE_ID, factor = 0.9, at = noon(today)))
        assertThat(unlocked(input(coffee))).contains(OTHER_DRINK)
    }

    @Test
    fun `new cup needs a cup beyond the seeded ones`() {
        assertThat(unlocked(input(cups = listOf(cup(1), cup(4))))).doesNotContain(NEW_CUP)
        assertThat(unlocked(input(cups = listOf(cup(1), cup(5))))).contains(NEW_CUP)
    }

    @Test
    fun `progress shared is driven by the input flag`() {
        assertThat(unlocked(input(shared = true))).containsExactly(PROGRESS_SHARED)
    }

    @Test
    fun `already unlocked ids are not reported again`() {
        val result = unlocked(input(dailyLogs(1), unlocked = setOf(FIRST_DRINK)))
        assertThat(result).doesNotContain(FIRST_DRINK)
        assertThat(result).contains(DAILY_GOAL)
    }

    @Test
    fun `day start shifts which day a late log belongs to`() {
        // 01:00 on the 21st counts for the 20th when the day starts at 03:00.
        val late = today.atTime(1, 0).atZone(TEST_ZONE).toInstant()
        val logs = listOf(
            drinkLog(id = 1, volume = 1_000.0, at = noon(today.minusDays(1))),
            drinkLog(id = 2, volume = 1_000.0, at = late),
        )
        val midnight = input(logs)
        assertThat(unlocked(midnight)).doesNotContain(DAILY_GOAL)
        assertThat(unlocked(midnight.copy(dayStartAt = LocalTime.of(3, 0)))).contains(DAILY_GOAL)
    }

    @Test
    fun `progress reports partial streaks barrels and full unlocks`() {
        val progress = AchievementEvaluator.progress(input(dailyLogs(3)))
        assertThat(progress[PERFECT_WEEK]).isWithin(1e-6f).of(3f / 7f)
        assertThat(progress[FIRST_DRINK]).isEqualTo(1f)
        assertThat(progress[BARREL_1]).isWithin(1e-4f).of((3 * goal / AchievementRules.BARREL_ML).toFloat())
        assertThat(progress.values.all { it in 0f..1f }).isTrue()
        assertThat(progress.keys).containsExactlyElementsIn(AchievementId.entries)
    }

    @Test
    fun `current streak progress survives until today is over`() {
        val endedYesterday = dailyLogs(3, endingOn = today.minusDays(1))
        assertThat(AchievementEvaluator.progress(input(endedYesterday))[PERFECT_WEEK]).isWithin(1e-6f).of(3f / 7f)
        val endedEarlier = dailyLogs(3, endingOn = today.minusDays(2))
        assertThat(AchievementEvaluator.progress(input(endedEarlier))[PERFECT_WEEK]).isEqualTo(0f)
    }
}
