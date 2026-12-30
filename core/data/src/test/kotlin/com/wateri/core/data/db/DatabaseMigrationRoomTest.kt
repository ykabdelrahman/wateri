package com.wateri.core.data.db

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Real SQLite (Robolectric): old files with data migrate step by step, validated against `core/data/schemas`. */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationRoomTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), WateriDatabase::class.java)

    @Test
    fun `v1 to v2 keeps every row and adds a null goalAtLogMl`() = runTest {
        helper.createDatabase(DB, 1).use { db ->
            db.insert("drink_log", SQLiteDatabase.CONFLICT_ABORT, v1Log(loggedAt = 1_000L, volume = 250.0))
            db.insert("drink_log", SQLiteDatabase.CONFLICT_ABORT, v1Log(loggedAt = 2_000L, volume = 500.0))
            db.execSQL("INSERT INTO reminder (timeOfDaySeconds, isEnabled, isDefault) VALUES (32400, 1, 1)")
            db.execSQL("INSERT INTO achievement (id, unlockedAt, progress) VALUES ('FIRST_DRINK', 1000, 1.0)")
        }

        // Validates the migrated schema against 2.json (columns, types, indices).
        helper.runMigrationsAndValidate(DB, 2, true, DatabaseMigrations.MIGRATION_1_2).use { db ->
            db.query("SELECT volumeMl, goalAtLogMl FROM drink_log ORDER BY loggedAt").use { cursor ->
                assertThat(cursor.count).isEqualTo(2)
                cursor.moveToFirst()
                assertThat(cursor.getDouble(0)).isEqualTo(250.0)
                assertThat(cursor.isNull(1)).isTrue()
            }
        }

        val room = Room.databaseBuilder(ApplicationProvider.getApplicationContext(), WateriDatabase::class.java, DB)
            .addMigrations(*DatabaseMigrations.ALL)
            .allowMainThreadQueries()
            .build()
        try {
            val first = room.drinkLogDao().get(1)!!
            assertThat(first.cupName).isEqualTo("Glass")
            assertThat(first.goalAtLogMl).isNull()
            assertThat(room.drinkLogDao().sumHydratedBetween(0, 10_000)).isEqualTo(750.0)
            assertThat(room.reminderDao().getAll().single().timeOfDaySeconds).isEqualTo(32_400)
            assertThat(room.achievementDao().getAll().single().unlockedAt).isEqualTo(1_000L)
        } finally {
            room.close()
        }
    }

    @Test
    fun `v2 to v3 keeps custom drinks and marks none archived`() = runTest {
        helper.createDatabase(DB, 2).use { db ->
            db.execSQL(
                "INSERT INTO drink_type (id, name, icon, colorHex, hydrationFactor, caffeineMgPer100ml, isActive, " +
                    "orderIndex, isCustom) VALUES (70, 'Kale juice', 'glass', '#00AA00', 0.9, 0.0, 1, 60, 1)",
            )
        }

        helper.runMigrationsAndValidate(DB, 3, true, *DatabaseMigrations.ALL).use { db ->
            db.query("SELECT name, isArchived, isActive FROM drink_type WHERE id = 70").use { cursor ->
                cursor.moveToFirst()
                assertThat(cursor.getString(0)).isEqualTo("Kale juice")
                assertThat(cursor.getInt(1)).isEqualTo(0)
                assertThat(cursor.getInt(2)).isEqualTo(1)
            }
        }
    }

    private fun v1Log(loggedAt: Long, volume: Double) = ContentValues().apply {
        put("loggedAt", loggedAt)
        put("volumeMl", volume)
        put("hydratedMl", volume)
        put("drinkTypeId", 1)
        put("cupName", "Glass")
        put("cupIcon", "glass")
        put("cupColorHex", "#2196F3")
        put("hydrationFactor", 1.0)
        put("source", "APP")
        putNull("notes")
        put("isArchived", 0)
    }

    private companion object {
        const val DB = "migration-test.db"
    }
}
