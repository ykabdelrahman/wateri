package com.wateri.core.domain.achievement

import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.Milliliters
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Pure achievement engine (analysis §5). [newlyUnlocked] returns ids earned now but not in
 * [AchievementInput.alreadyUnlocked]; [progress] gives 0..1 for every id (1 = earned).
 * A day counts as goal-met against the goal recorded on that day's logs (`DayGoal`), else the current goal.
 */
object AchievementEvaluator {
    fun newlyUnlocked(input: AchievementInput): Set<AchievementId> =
        Facts.of(input).let { facts -> AchievementId.entries.filter { progressOf(it, facts) >= 1f }.toSet() } -
            input.alreadyUnlocked

    operator fun invoke(input: AchievementInput): Set<AchievementId> = newlyUnlocked(input)

    fun progress(input: AchievementInput): Map<AchievementId, Float> {
        val facts = Facts.of(input)
        return AchievementId.entries.associateWith { id ->
            if (id in input.alreadyUnlocked) 1f else progressOf(id, facts)
        }
    }

    private fun progressOf(id: AchievementId, facts: Facts): Float {
        AchievementRules.GOAL_STREAK_DAYS[id]?.let { days ->
            return streakProgress(facts.longestGoalStreak, facts.currentGoalStreak, days)
        }
        AchievementRules.OVERACHIEVER_DAYS[id]?.let { days ->
            return streakProgress(facts.longestOverStreak, facts.currentOverStreak, days)
        }
        AchievementRules.BARRELS[id]?.let { barrels ->
            return ratio(facts.total.value, barrels * AchievementRules.BARREL_ML)
        }
        AchievementRules.ANNIVERSARY_YEARS[id]?.let { years ->
            return ratio(facts.yearsSinceFirstUse, years.toDouble())
        }
        return when (id) {
            AchievementId.FIRST_DRINK -> flag(facts.hasAnyLog)
            AchievementId.DAILY_GOAL -> flag(facts.goalDays.isNotEmpty())
            AchievementId.PROGRESS_SHARED -> flag(facts.progressShared)
            AchievementId.NEW_CUP -> flag(facts.hasCustomCup)
            AchievementId.OTHER_DRINK -> flag(facts.hasOtherDrink)
            else -> 0f
        }
    }

    private fun streakProgress(longest: Int, current: Int, required: Int): Float =
        if (longest >= required) 1f else ratio(current.toDouble(), required.toDouble())

    private fun ratio(value: Double, target: Double): Float =
        if (target <= 0.0) 0f else (value / target).coerceIn(0.0, 1.0).toFloat()

    private fun flag(value: Boolean): Float = if (value) 1f else 0f

    private class Facts(
        val total: Milliliters,
        val goalDays: Set<LocalDate>,
        val longestGoalStreak: Int,
        val currentGoalStreak: Int,
        val longestOverStreak: Int,
        val currentOverStreak: Int,
        val yearsSinceFirstUse: Double,
        val hasAnyLog: Boolean,
        val hasOtherDrink: Boolean,
        val hasCustomCup: Boolean,
        val progressShared: Boolean,
    ) {
        companion object {
            fun of(input: AchievementInput): Facts {
                val logs = input.logs.filterNot { it.isArchived }
                val days = DailyTotals.of(logs, input.dayStartAt, input.zone, input.goal)
                val goalDays = days.filterValues { it.reached() }.keys
                val overDays = days.filterValues { it.reached(AchievementRules.OVERACHIEVER_RATIO) }.keys
                val firstUse = input.firstUseDate ?: days.keys.minOrNull()
                return Facts(
                    total = days.values.fold(Milliliters.ZERO) { sum, day -> sum + day.total },
                    goalDays = goalDays,
                    longestGoalStreak = Streaks.longest(goalDays),
                    currentGoalStreak = Streaks.current(goalDays, input.today),
                    longestOverStreak = Streaks.longest(overDays),
                    currentOverStreak = Streaks.current(overDays, input.today),
                    yearsSinceFirstUse = firstUse?.let { wholeYears(it, input.today) } ?: 0.0,
                    hasAnyLog = logs.isNotEmpty(),
                    hasOtherDrink = logs.any { it.drinkTypeId != DrinkCatalog.WATER_ID },
                    hasCustomCup = input.cups.any { it.id !in DefaultCups.ids },
                    progressShared = input.progressShared,
                )
            }

            private fun wholeYears(from: LocalDate, to: LocalDate): Double {
                val years = ChronoUnit.YEARS.between(from, to)
                val anchor = from.plusYears(years)
                val nextAnchor = from.plusYears(years + 1)
                val fraction = ChronoUnit.DAYS.between(anchor, to).toDouble() /
                    ChronoUnit.DAYS.between(anchor, nextAnchor)
                // Whole years count fully; the fraction only feeds partial progress, never an unlock.
                return years + fraction.coerceAtMost(0.999)
            }
        }
    }
}
