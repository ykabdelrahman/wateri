package com.wateri.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wateri.core.data.db.dao.AchievementDao
import com.wateri.core.data.db.dao.CupDao
import com.wateri.core.data.db.dao.DrinkLogDao
import com.wateri.core.data.db.dao.DrinkTypeDao
import com.wateri.core.data.db.dao.ReminderDao
import com.wateri.core.data.db.entity.AchievementEntity
import com.wateri.core.data.db.entity.CupEntity
import com.wateri.core.data.db.entity.DrinkLogEntity
import com.wateri.core.data.db.entity.DrinkTypeEntity
import com.wateri.core.data.db.entity.ReminderEntity

/**
 * `wateri.db`. Profile and settings live in DataStore, not here. Schemas are exported to `core/data/schemas`;
 * every version bump needs a migration in [DatabaseMigrations].
 */
@Database(
    entities = [
        DrinkLogEntity::class,
        CupEntity::class,
        DrinkTypeEntity::class,
        ReminderEntity::class,
        AchievementEntity::class,
    ],
    version = WateriDatabase.VERSION,
    exportSchema = true,
)
abstract class WateriDatabase : RoomDatabase() {
    abstract fun drinkLogDao(): DrinkLogDao

    abstract fun cupDao(): CupDao

    abstract fun drinkTypeDao(): DrinkTypeDao

    abstract fun reminderDao(): ReminderDao

    abstract fun achievementDao(): AchievementDao

    companion object {
        const val NAME = "wateri.db"
        const val VERSION = 5
    }
}
