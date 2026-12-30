package com.wateri.core.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = CupEntity.TABLE)
data class CupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val orderIndex: Int,
    val name: String,
    val volumeMl: Double,
    val icon: String,
    val colorHex: String,
    val drinkTypeId: Long,
    val hydrationFactor: Double,
    val isArchived: Boolean,
) {
    companion object {
        const val TABLE = "cup"
    }
}
