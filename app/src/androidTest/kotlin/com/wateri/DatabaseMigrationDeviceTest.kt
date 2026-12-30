package com.wateri

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.db.DatabaseMigrations
import com.wateri.core.data.db.WateriDatabase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The v1 → v2 migration on the device's own SQLite (the JVM twin in `core/data` runs it on Robolectric's).
 * Schemas come from `core/data/schemas`, added to this source set's assets in `app/build.gradle.kts`.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationDeviceTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), WateriDatabase::class.java)

    @Test
    fun v1ToV2KeepsLogsAndAddsANullGoal() {
        helper.createDatabase(DB, 1).use { db ->
            val log = ContentValues().apply {
                put("loggedAt", 1_000L)
                put("volumeMl", 250.0)
                put("hydratedMl", 250.0)
                put("drinkTypeId", 1)
                put("cupName", "Glass")
                put("cupIcon", "glass")
                put("cupColorHex", "#2196F3")
                put("hydrationFactor", 1.0)
                put("source", "APP")
                put("isArchived", 0)
            }
            db.insert("drink_log", SQLiteDatabase.CONFLICT_ABORT, log)
        }

        helper.runMigrationsAndValidate(DB, 2, true, *DatabaseMigrations.ALL).use { db ->
            db.query("SELECT cupName, goalAtLogMl FROM drink_log").use { cursor ->
                assertThat(cursor.moveToFirst()).isTrue()
                assertThat(cursor.getString(0)).isEqualTo("Glass")
                assertThat(cursor.isNull(1)).isTrue()
            }
        }
    }

    private companion object {
        const val DB = "migration-device-test.db"
    }
}
