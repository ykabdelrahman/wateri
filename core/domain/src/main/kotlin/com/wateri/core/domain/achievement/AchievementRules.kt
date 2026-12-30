package com.wateri.core.domain.achievement

import com.wateri.core.model.achievement.AchievementId

/** Thresholds taken from the original (`fb.getDayFactor`, `getBarrelAmount`, `ck7`). */
object AchievementRules {
    /**
     * One "barrel" as the original counts it: `fb.getBarrelAmount()` returns 5,504 per barrel, a value from the
     * app's US-ounce heritage, so 5,504 oz × 29.5735 ml ≈ 162,772.5 ml (about 1.37 US liquid barrels).
     */
    const val BARREL_OUNCES = 5_504
    const val BARREL_ML = BARREL_OUNCES * 29.5735

    /** Overachiever days need at least 115 % of the goal. */
    const val OVERACHIEVER_RATIO = 1.15

    /** Consecutive goal-met days required. */
    val GOAL_STREAK_DAYS: Map<AchievementId, Int> = mapOf(
        AchievementId.PERFECT_WEEK to 7,
        AchievementId.HYDRATION_HABIT_EVOLVED to 21,
        AchievementId.GOAL_DAYS_30 to 30,
        AchievementId.GOAL_DAYS_60 to 60,
        AchievementId.GOAL_DAYS_90 to 90,
        AchievementId.GOAL_DAYS_120 to 120,
    )

    /** Consecutive overachiever days required. */
    val OVERACHIEVER_DAYS: Map<AchievementId, Int> = mapOf(
        AchievementId.OVERACHIEVER_LEVEL_1 to 5,
        AchievementId.OVERACHIEVER_LEVEL_2 to 28,
    )

    /** Barrels of total hydration required. */
    val BARRELS: Map<AchievementId, Int> = AchievementId.entries
        .filter { it.name.startsWith("BARREL_") }
        .associateWith { it.threshold }

    /** Years since first use. */
    val ANNIVERSARY_YEARS: Map<AchievementId, Int> = AchievementId.entries
        .filter { it.name.startsWith("ANNIVERSARY_") }
        .associateWith { it.threshold }
}
