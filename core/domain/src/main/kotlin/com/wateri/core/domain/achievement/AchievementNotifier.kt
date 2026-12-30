package com.wateri.core.domain.achievement

import com.wateri.core.model.achievement.AchievementId

/**
 * Posts "Achievement unlocked" on the achievements notification channel. Used only for drinks logged while the
 * app is in the background (notification quick-log, widget); the caller checks the user's setting.
 */
interface AchievementNotifier {
    fun notifyUnlocked(ids: Set<AchievementId>)
}
