package com.wateri.core.model.achievement

import com.wateri.core.model.achievement.AchievementCategory.ANNIVERSARY
import com.wateri.core.model.achievement.AchievementCategory.EXPLORATION
import com.wateri.core.model.achievement.AchievementCategory.MILESTONE
import com.wateri.core.model.achievement.AchievementCategory.STREAK
import com.wateri.core.model.achievement.AchievementCategory.VOLUME

/** Every achievement from the original app (analysis §5). [threshold] = days, litres×1000 barrels, or years. */
enum class AchievementId(val category: AchievementCategory, val threshold: Int = 1) {
    FIRST_DRINK(MILESTONE),
    DAILY_GOAL(MILESTONE),
    PERFECT_WEEK(STREAK, 7),
    HYDRATION_HABIT_EVOLVED(MILESTONE),
    PROGRESS_SHARED(MILESTONE),
    OVERACHIEVER_LEVEL_1(MILESTONE),
    OVERACHIEVER_LEVEL_2(MILESTONE),
    BARREL_1(VOLUME, 1),
    BARREL_5(VOLUME, 5),
    BARREL_10(VOLUME, 10),
    BARREL_20(VOLUME, 20),
    BARREL_50(VOLUME, 50),
    GOAL_DAYS_30(STREAK, 30),
    GOAL_DAYS_60(STREAK, 60),
    GOAL_DAYS_90(STREAK, 90),
    GOAL_DAYS_120(STREAK, 120),
    ANNIVERSARY_1(ANNIVERSARY, 1),
    ANNIVERSARY_2(ANNIVERSARY, 2),
    ANNIVERSARY_3(ANNIVERSARY, 3),
    ANNIVERSARY_4(ANNIVERSARY, 4),
    ANNIVERSARY_5(ANNIVERSARY, 5),
    ANNIVERSARY_6(ANNIVERSARY, 6),
    ANNIVERSARY_7(ANNIVERSARY, 7),
    ANNIVERSARY_8(ANNIVERSARY, 8),
    ANNIVERSARY_9(ANNIVERSARY, 9),
    ANNIVERSARY_10(ANNIVERSARY, 10),
    ANNIVERSARY_11(ANNIVERSARY, 11),
    NEW_CUP(EXPLORATION),
    OTHER_DRINK(EXPLORATION),
}
