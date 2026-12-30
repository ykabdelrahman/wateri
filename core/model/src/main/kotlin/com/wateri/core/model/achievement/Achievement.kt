package com.wateri.core.model.achievement

import java.time.Instant

/** Progress toward one achievement; [progress] is 0.0..1.0 and [unlockedAt] is set once earned. */
data class Achievement(val id: AchievementId, val unlockedAt: Instant? = null, val progress: Float = 0f) {
    init {
        require(progress in 0f..1f) { "progress must be in 0..1, was $progress" }
    }

    val isUnlocked: Boolean get() = unlockedAt != null
}
