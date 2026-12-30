package com.wateri.core.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** One logged drink. [loggedAt] is epoch millis; cup fields and [goalAtLogMl] (added in v2) are snapshots. */
@Entity(tableName = DrinkLogEntity.TABLE, indices = [Index("loggedAt")])
data class DrinkLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val loggedAt: Long,
    val volumeMl: Double,
    val hydratedMl: Double,
    val drinkTypeId: Long,
    val cupName: String,
    val cupIcon: String,
    val cupColorHex: String,
    val hydrationFactor: Double,
    val source: String,
    val notes: String?,
    val isArchived: Boolean,
    val goalAtLogMl: Double?,
) {
    companion object {
        const val TABLE = "drink_log"
    }
}
