package com.wateri.core.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A STATIC reminder slot; [timeOfDaySeconds] = seconds after local midnight. */
@Entity(tableName = ReminderEntity.TABLE)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val timeOfDaySeconds: Int,
    val isEnabled: Boolean,
    val isDefault: Boolean,
) {
    companion object {
        const val TABLE = "reminder"
    }
}
