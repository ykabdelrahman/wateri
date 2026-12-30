package com.wateri.core.designsystem.achievement

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.wateri.core.designsystem.R
import com.wateri.core.model.achievement.AchievementCategory
import com.wateri.core.model.achievement.AchievementId

/** Title and one-line description of an achievement; descriptions state the real unlock rule. */
data class AchievementText(val title: String, val description: String)

/**
 * Display copy for every [AchievementId] (strings `ds_achievement_*`), shared by Home's celebration sheet and
 * the Achievements tab.
 */
object AchievementCopy {
    /**
     * [barrelVolume] formats the total volume of n barrels in the user's unit (e.g. "813.86 L"); callers own it
     * because the barrel size and volume formatting live outside the design system.
     */
    @Composable
    fun text(id: AchievementId, barrelVolume: (barrels: Int) -> String): AchievementText = when (id.category) {
        AchievementCategory.VOLUME -> AchievementText(
            pluralStringResource(R.plurals.ds_achievement_barrels, id.threshold, id.threshold),
            pluralStringResource(
                R.plurals.ds_achievement_barrels_desc,
                id.threshold,
                id.threshold,
                barrelVolume(id.threshold),
            ),
        )

        AchievementCategory.ANNIVERSARY -> AchievementText(
            pluralStringResource(R.plurals.ds_achievement_anniversary, id.threshold, id.threshold),
            pluralStringResource(R.plurals.ds_achievement_anniversary_desc, id.threshold, id.threshold),
        )

        AchievementCategory.STREAK -> if (id == AchievementId.PERFECT_WEEK) fixed(id) else goalDays(id)

        else -> fixed(id)
    }

    /** The same title as [text], outside composition (notifications); pass app-language [resources]. */
    fun title(resources: Resources, id: AchievementId): String = when (id.category) {
        AchievementCategory.VOLUME ->
            resources.getQuantityString(R.plurals.ds_achievement_barrels, id.threshold, id.threshold)

        AchievementCategory.ANNIVERSARY ->
            resources.getQuantityString(R.plurals.ds_achievement_anniversary, id.threshold, id.threshold)

        AchievementCategory.STREAK -> if (id == AchievementId.PERFECT_WEEK) {
            resources.getString(strings.getValue(id).first)
        } else {
            resources.getQuantityString(R.plurals.ds_achievement_goal_days, id.threshold, id.threshold)
        }

        else -> resources.getString(strings.getValue(id).first)
    }

    @Composable
    private fun goalDays(id: AchievementId) = AchievementText(
        pluralStringResource(R.plurals.ds_achievement_goal_days, id.threshold, id.threshold),
        pluralStringResource(R.plurals.ds_achievement_goal_days_desc, id.threshold, id.threshold),
    )

    @Composable
    private fun fixed(id: AchievementId): AchievementText {
        val (title, description) = strings.getValue(id)
        return AchievementText(stringResource(title), stringResource(description))
    }

    private val strings: Map<AchievementId, Pair<Int, Int>> = mapOf(
        AchievementId.FIRST_DRINK to (R.string.ds_achievement_first_drink to R.string.ds_achievement_first_drink_desc),
        AchievementId.DAILY_GOAL to (R.string.ds_achievement_daily_goal to R.string.ds_achievement_daily_goal_desc),
        AchievementId.PERFECT_WEEK to
            (R.string.ds_achievement_perfect_week to R.string.ds_achievement_perfect_week_desc),
        AchievementId.HYDRATION_HABIT_EVOLVED to (R.string.ds_achievement_habit to R.string.ds_achievement_habit_desc),
        AchievementId.PROGRESS_SHARED to (R.string.ds_achievement_shared to R.string.ds_achievement_shared_desc),
        AchievementId.OVERACHIEVER_LEVEL_1 to
            (R.string.ds_achievement_overachiever_1 to R.string.ds_achievement_overachiever_1_desc),
        AchievementId.OVERACHIEVER_LEVEL_2 to
            (R.string.ds_achievement_overachiever_2 to R.string.ds_achievement_overachiever_2_desc),
        AchievementId.NEW_CUP to (R.string.ds_achievement_new_cup to R.string.ds_achievement_new_cup_desc),
        AchievementId.OTHER_DRINK to (R.string.ds_achievement_other_drink to R.string.ds_achievement_other_drink_desc),
    )
}
