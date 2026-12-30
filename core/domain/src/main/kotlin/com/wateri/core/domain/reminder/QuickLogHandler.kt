package com.wateri.core.domain.reminder

import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLogSource

/** Logs one of the user's cups from outside the UI (notification action, widget, shortcut). */
interface QuickLogHandler {
    /** Returns the achievements this drink unlocked (empty when none, or when the cup is gone). */
    suspend fun logCup(cupId: Long, source: DrinkLogSource): Set<AchievementId>
}
