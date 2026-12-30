package com.wateri.feature.achievements

import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import java.time.LocalDate

enum class AchievementsTab { ALL, ACHIEVED }

/** The four groups of the original screen, in display order. */
enum class AchievementSection(val ids: List<AchievementId>) {
    DAILY(listOf(AchievementId.DAILY_GOAL)),
    CHALLENGES(
        listOf(
            AchievementId.FIRST_DRINK,
            AchievementId.PERFECT_WEEK,
            AchievementId.HYDRATION_HABIT_EVOLVED,
            AchievementId.PROGRESS_SHARED,
            AchievementId.OVERACHIEVER_LEVEL_1,
            AchievementId.OVERACHIEVER_LEVEL_2,
            AchievementId.BARREL_1,
            AchievementId.BARREL_5,
            AchievementId.BARREL_10,
            AchievementId.BARREL_20,
            AchievementId.BARREL_50,
            AchievementId.GOAL_DAYS_30,
            AchievementId.GOAL_DAYS_60,
            AchievementId.GOAL_DAYS_90,
            AchievementId.GOAL_DAYS_120,
        ),
    ),
    ANNIVERSARIES(AchievementId.entries.filter { it.name.startsWith("ANNIVERSARY_") }),
    EXPLORATION(listOf(AchievementId.NEW_CUP, AchievementId.OTHER_DRINK)),
}

/**
 * One badge. [unlockedOn] = the day it was first earned. [progress] is 0..1 toward it; for the Daily goal it is
 * *today's* progress, and [lit] (drawn in colour) means today's goal is met rather than "ever unlocked".
 */
data class BadgeUi(val id: AchievementId, val unlockedOn: LocalDate?, val progress: Float, val lit: Boolean) {
    val isUnlocked: Boolean get() = unlockedOn != null
}

data class BadgeGroup(val section: AchievementSection, val badges: List<BadgeUi>)

/** Today's hydration, shown on the Daily goal row. */
data class TodayProgress(
    val total: Milliliters = Milliliters.ZERO,
    val goal: Milliliters = Milliliters.ZERO,
    val unit: VolumeUnit = VolumeUnit.ML,
)

data class AchievementsUiState(
    val isLoading: Boolean = true,
    val tab: AchievementsTab = AchievementsTab.ALL,
    /** Groups for the selected tab; Achieved drops locked badges and empty groups. */
    val groups: List<BadgeGroup> = emptyList(),
    val unlockedCount: Int = 0,
    val totalCount: Int = AchievementId.entries.size,
    val today: TodayProgress = TodayProgress(),
    /** Badge whose detail sheet is open. */
    val selected: BadgeUi? = null,
)
