package com.wateri.core.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.drink.HydrationFactor

/** Schema migrations for [WateriDatabase]; the SQL lives in constants so JVM tests can check it. */
object DatabaseMigrations {
    /** v2: `drink_log.goalAtLogMl` (nullable REAL) — the daily goal snapshotted when the drink was logged. */
    const val SQL_1_2 = "ALTER TABLE `drink_log` ADD COLUMN `goalAtLogMl` REAL"

    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(SQL_1_2)
        }
    }

    /** v3: `drink_type.isArchived` — a deleted custom drink that logs or cups still reference stays, hidden. */
    const val SQL_2_3 = "ALTER TABLE `drink_type` ADD COLUMN `isArchived` INTEGER NOT NULL DEFAULT 0"

    val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(SQL_2_3)
        }
    }

    /**
     * The ids v4 retired, frozen: installed v4 databases already ran this list, so later retirements get their own
     * migration ([SQL_4_5]) instead of growing this one.
     */
    private const val RETIRED_V4 = "16,17,18,47,48,49,50,51,52,53,54,55,58"
    private val retiredV5 = DrinkCatalog.TRACE_ALCOHOL_IDS.sorted().joinToString(",")
    private val fallbackCup = DefaultCups.all.first()
    private const val MAX = HydrationFactor.MAX

    /** Adds the default Water cup when no active cup is left. */
    private val fallbackCupSql =
        "INSERT INTO `cup` (`orderIndex`, `name`, `volumeMl`, `icon`, `colorHex`, `drinkTypeId`, `hydrationFactor`, " +
            "`isArchived`) SELECT 0, '${fallbackCup.name}', ${fallbackCup.volume.value}, '${fallbackCup.icon}', " +
            "'${fallbackCup.colorHex}', ${fallbackCup.drinkTypeId}, ${fallbackCup.hydrationFactor.value}, 0 " +
            "WHERE NOT EXISTS (SELECT 1 FROM `cup` WHERE `isArchived` = 0)"

    /**
     * v4 (data only, schema unchanged; tester feedback, December 2026). Alcohol is retired: its seeded types become
     * inactive and archived, and cups on them are archived. No drink counts for more than its volume: factors above
     * 1.0 on drink types and cups are capped. If that leaves no active cup, a default Water cup is added. Logs are
     * history and are not touched. [com.wateri.core.domain.drink.DrinkPolicy] does the same for JSON backups.
     */
    val SQL_3_4: List<String> = listOf(
        "UPDATE `drink_type` SET `isActive` = 0, `isArchived` = 1 WHERE `isCustom` = 0 AND `id` IN ($RETIRED_V4)",
        "UPDATE `drink_type` SET `hydrationFactor` = $MAX WHERE `hydrationFactor` > $MAX",
        "UPDATE `cup` SET `isArchived` = 1 WHERE `isArchived` = 0 AND `drinkTypeId` IN ($RETIRED_V4)",
        "UPDATE `cup` SET `hydrationFactor` = $MAX WHERE `hydrationFactor` > $MAX",
        fallbackCupSql,
    )

    val MIGRATION_3_4: Migration = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            SQL_3_4.forEach(db::execSQL)
        }
    }

    /**
     * v5 (data only, schema unchanged; owner request, December 2026: "remove anything with alcohol"). The fermented
     * drinks with trace alcohol (Kombucha, Kefir, Kvass) are retired the way v4 retired alcohol: their seeded types
     * become inactive and archived, cups on them are archived, and a default Water cup is added if no active cup is
     * left. Factors were already capped in v4. Logs are history and are not touched.
     */
    val SQL_4_5: List<String> = listOf(
        "UPDATE `drink_type` SET `isActive` = 0, `isArchived` = 1 WHERE `isCustom` = 0 AND `id` IN ($retiredV5)",
        "UPDATE `cup` SET `isArchived` = 1 WHERE `isArchived` = 0 AND `drinkTypeId` IN ($retiredV5)",
        fallbackCupSql,
    )

    val MIGRATION_4_5: Migration = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            SQL_4_5.forEach(db::execSQL)
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
}
