package com.wateri.core.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = DrinkTypeEntity.TABLE)
data class DrinkTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    val icon: String,
    val colorHex: String,
    val hydrationFactor: Double,
    val caffeineMgPer100ml: Double,
    val isActive: Boolean,
    val orderIndex: Int,
    val isCustom: Boolean,
    /** v3: a deleted custom drink that logs or cups still reference. */
    @ColumnInfo(defaultValue = "0") val isArchived: Boolean = false,
) {
    companion object {
        const val TABLE = "drink_type"
    }
}
