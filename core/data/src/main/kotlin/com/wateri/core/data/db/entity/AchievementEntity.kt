package com.wateri.core.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Unlock state keyed by `AchievementId.name`; [unlockedAt] is epoch millis or null. */
@Entity(tableName = AchievementEntity.TABLE)
data class AchievementEntity(@PrimaryKey val id: String, val unlockedAt: Long?, val progress: Float) {
    companion object {
        const val TABLE = "achievement"
    }
}
