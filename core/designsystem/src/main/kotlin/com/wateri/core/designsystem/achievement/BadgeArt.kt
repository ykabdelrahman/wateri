package com.wateri.core.designsystem.achievement

import androidx.annotation.DrawableRes
import com.wateri.core.designsystem.R
import com.wateri.core.model.achievement.AchievementCategory
import com.wateri.core.model.achievement.AchievementId

/** The medallion silhouettes; each family of achievements has its own. */
enum class MedallionShape { SHIELD, HEXAGON, COIN, ROSETTE, SEAL, SQUIRCLE }

/** Badge colourways (light → deep gradient). [WATER] follows the app theme's accent. */
enum class BadgeTone { WATER, TEAL, VIOLET, GOLD, CORAL }

/**
 * How one achievement's badge is drawn: a [shape] in a [tone], with a [glyph]; counted badges add a [numeral]
 * (barrels, days, years). With [wreath] the glyph frames the numeral instead of sitting above it.
 */
data class BadgeArt(
    val shape: MedallionShape,
    val tone: BadgeTone,
    @param:DrawableRes val glyph: Int,
    val numeral: String? = null,
    val wreath: Boolean = false,
)

/** The badge art for every achievement. */
object AchievementBadges {
    /** Every [AchievementId] → its distinct badge (medallion, colourway, glyph drawable, numeral). */
    fun forId(id: AchievementId): BadgeArt = badgeArt(id)
}

private fun badgeArt(id: AchievementId): BadgeArt = when (id.category) {
    AchievementCategory.VOLUME ->
        BadgeArt(MedallionShape.COIN, BadgeTone.TEAL, R.drawable.badge_glyph_barrel, id.threshold.toString())

    AchievementCategory.ANNIVERSARY ->
        BadgeArt(
            MedallionShape.SEAL,
            BadgeTone.GOLD,
            R.drawable.badge_glyph_laurel,
            id.threshold.toString(),
            wreath = true,
        )

    AchievementCategory.STREAK -> if (id == AchievementId.PERFECT_WEEK) {
        BadgeArt(MedallionShape.HEXAGON, BadgeTone.VIOLET, R.drawable.badge_glyph_star)
    } else {
        BadgeArt(MedallionShape.ROSETTE, BadgeTone.VIOLET, R.drawable.badge_glyph_calendar, id.threshold.toString())
    }

    AchievementCategory.EXPLORATION -> if (id == AchievementId.NEW_CUP) {
        BadgeArt(MedallionShape.SQUIRCLE, BadgeTone.CORAL, R.drawable.badge_glyph_cup_plus)
    } else {
        BadgeArt(MedallionShape.SQUIRCLE, BadgeTone.TEAL, R.drawable.badge_glyph_teacup)
    }

    AchievementCategory.MILESTONE -> milestone(id)
}

private fun milestone(id: AchievementId): BadgeArt = when (id) {
    AchievementId.DAILY_GOAL -> BadgeArt(MedallionShape.SHIELD, BadgeTone.WATER, R.drawable.badge_glyph_drop_check)

    AchievementId.HYDRATION_HABIT_EVOLVED -> BadgeArt(
        MedallionShape.HEXAGON,
        BadgeTone.TEAL,
        R.drawable.badge_glyph_sprout,
    )

    AchievementId.PROGRESS_SHARED -> BadgeArt(MedallionShape.HEXAGON, BadgeTone.CORAL, R.drawable.badge_glyph_share)

    AchievementId.OVERACHIEVER_LEVEL_1 -> BadgeArt(
        MedallionShape.HEXAGON,
        BadgeTone.GOLD,
        R.drawable.badge_glyph_chevron_one,
    )

    AchievementId.OVERACHIEVER_LEVEL_2 -> BadgeArt(
        MedallionShape.HEXAGON,
        BadgeTone.GOLD,
        R.drawable.badge_glyph_chevron_two,
    )

    else -> BadgeArt(MedallionShape.HEXAGON, BadgeTone.WATER, R.drawable.badge_glyph_glass)
}
