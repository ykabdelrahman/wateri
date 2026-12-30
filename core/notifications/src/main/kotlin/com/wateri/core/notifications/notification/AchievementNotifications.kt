package com.wateri.core.notifications.notification

import com.wateri.core.domain.achievement.AchievementNotifier
import com.wateri.core.model.achievement.AchievementId
import javax.inject.Inject

/**
 * The display title of an achievement in the app language. Provided by `:app`, because the copy lives in the
 * design system, which this module does not depend on (like [com.wateri.core.notifications.receiver.QuickLogSound]).
 */
fun interface AchievementTitles {
    fun title(id: AchievementId): String
}

/** [AchievementNotifier] that posts one "Achievement unlocked" notification listing every new badge. */
class AndroidAchievementNotifier @Inject constructor(
    private val poster: NotificationPoster,
    private val titles: AchievementTitles,
) : AchievementNotifier {
    override fun notifyUnlocked(ids: Set<AchievementId>) {
        if (ids.isEmpty()) return
        poster.showAchievements(AchievementContent(ids.sortedBy { it.ordinal }.map(titles::title)))
    }
}
