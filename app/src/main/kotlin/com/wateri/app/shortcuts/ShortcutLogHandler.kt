package com.wateri.app.shortcuts

import com.wateri.core.domain.reminder.QuickLogHandler
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLogSource
import javax.inject.Inject

/** A shortcut log: the cup (for the Home snackbar) and the achievements it unlocked (for Home's celebration). */
data class ShortcutLog(val cup: Cup, val unlocked: Set<AchievementId>)

/** Logs the cup a launcher shortcut names; null if it no longer exists. */
class ShortcutLogHandler @Inject constructor(private val quickLog: QuickLogHandler, private val cups: CupRepository) {
    suspend fun logCup(cupId: Long): ShortcutLog? {
        val cup = cups.get(cupId)?.takeUnless { it.isArchived } ?: return null
        return ShortcutLog(cup, quickLog.logCup(cup.id, DrinkLogSource.SHORTCUT))
    }
}
