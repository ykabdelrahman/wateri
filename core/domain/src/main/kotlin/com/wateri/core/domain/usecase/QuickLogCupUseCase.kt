package com.wateri.core.domain.usecase

import com.wateri.core.domain.achievement.AchievementNotifier
import com.wateri.core.domain.reminder.QuickLogHandler
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLogSource
import javax.inject.Inject

/**
 * [QuickLogHandler] for notifications, widgets and shortcuts: logs a cup now. Unknown/archived cups are ignored.
 * Achievements a background log ([BACKGROUND_SOURCES]) unlocks are announced as a notification when the user's
 * "Achievements" notification setting is on; a shortcut opens the app, which celebrates them in-app instead.
 */
class QuickLogCupUseCase @Inject constructor(
    private val cups: CupRepository,
    private val logDrink: LogDrinkUseCase,
    private val settings: SettingsRepository,
    private val notifier: AchievementNotifier,
) : QuickLogHandler {
    override suspend fun logCup(cupId: Long, source: DrinkLogSource): Set<AchievementId> {
        val cup = cups.get(cupId)?.takeUnless { it.isArchived } ?: return emptySet()
        val unlocked = logDrink(LogDrinkRequest.fromCup(cup, source = source)).newAchievements
        if (unlocked.isNotEmpty() && source in BACKGROUND_SOURCES && settings.get().achievementNotifications) {
            notifier.notifyUnlocked(unlocked)
        }
        return unlocked
    }

    companion object {
        /** Logs made without the app on screen. */
        val BACKGROUND_SOURCES = setOf(DrinkLogSource.NOTIFICATION, DrinkLogSource.WIDGET)
    }
}
