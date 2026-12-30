package com.wateri.core.data.db

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.db.seed.SeedStatements
import com.wateri.core.domain.drink.DrinkCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** v4 → v5: Kombucha, Kefir and Kvass (trace alcohol) retired, never zero active cups, history untouched. */
@RunWith(AndroidJUnit4::class)
class DatabaseMigration45Test {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), WateriDatabase::class.java)

    /** A v4 install: Kombucha, Kefir and Kvass still offered (Kefir active), plus the cups given in [cups]. */
    private fun SupportSQLiteDatabase.seedV4(cups: List<String>) {
        execSQL(TYPE, arrayOf<Any>(3, "Water", "small_water", 1.0, 1, 2, 0))
        execSQL(TYPE, arrayOf<Any>(16, "Beer", "small_beer", 0.9, 0, 15, 1))
        execSQL(TYPE, arrayOf<Any>(20, "Kombucha", "small_kombucha", 1.0, 0, 19, 0))
        execSQL(TYPE, arrayOf<Any>(25, "Ayran", "small_ayran", 1.0, 0, 24, 0))
        execSQL(TYPE, arrayOf<Any>(26, "Kefir", "small_kefir", 1.0, 1, 25, 0))
        execSQL(TYPE, arrayOf<Any>(30, "Kvass", "small_kvass", 1.0, 0, 29, 0))
        cups.forEach(::execSQL)
        execSQL(
            "INSERT INTO drink_log (loggedAt, volumeMl, hydratedMl, drinkTypeId, cupName, cupIcon, cupColorHex, " +
                "hydrationFactor, source, notes, isArchived, goalAtLogMl) VALUES (1000, 300.0, 300.0, 26, 'Kefir', " +
                "'small_kefir', '#D2DCD2', 1.0, 'APP', NULL, 0, 2000.0)",
        )
    }

    private fun migrate(): SupportSQLiteDatabase = helper.runMigrationsAndValidate(DB, 5, true, *DatabaseMigrations.ALL)

    @Test
    fun `trace alcohol types are archived and ordinary drinks stay`() {
        helper.createDatabase(DB, 4).use { it.seedV4(listOf(cup(1, "Glass", 3))) }

        migrate().use { db ->
            db.query("SELECT id, isActive, isArchived FROM drink_type ORDER BY id").use { c ->
                val rows = buildMap { while (c.moveToNext()) put(c.getLong(0), c.getInt(1) to c.getInt(2)) }
                assertThat(rows[20]).isEqualTo(0 to 1)
                assertThat(rows[26]).isEqualTo(0 to 1)
                assertThat(rows[30]).isEqualTo(0 to 1)
                assertThat(rows[16]).isEqualTo(0 to 1)
                assertThat(rows[3]).isEqualTo(1 to 0)
                assertThat(rows[25]).isEqualTo(0 to 0)
            }
        }
    }

    @Test
    fun `cups on trace alcohol drinks are archived and logs keep their history`() {
        helper.createDatabase(DB, 4).use { it.seedV4(listOf(cup(1, "Glass", 3), cup(2, "Kefir", 26))) }

        migrate().use { db ->
            db.query("SELECT id, isArchived FROM cup ORDER BY id").use { c ->
                val rows = buildMap { while (c.moveToNext()) put(c.getLong(0), c.getInt(1)) }
                assertThat(rows).containsExactly(1L, 0, 2L, 1)
            }
            db.query("SELECT drinkTypeId, hydratedMl, cupName FROM drink_log").use { c ->
                c.moveToFirst()
                assertThat(c.getLong(0)).isEqualTo(26L)
                assertThat(c.getDouble(1)).isEqualTo(300.0)
                assertThat(c.getString(2)).isEqualTo("Kefir")
            }
        }
    }

    @Test
    fun `a user whose only cup was kvass gets a Water cup`() = runTest {
        helper.createDatabase(DB, 4).use { it.seedV4(listOf(cup(1, "Kvass", 30))) }
        migrate().close()

        val room = Room.databaseBuilder(ApplicationProvider.getApplicationContext(), WateriDatabase::class.java, DB)
            .addMigrations(*DatabaseMigrations.ALL)
            .allowMainThreadQueries()
            .build()
        try {
            val active = room.cupDao().getActive()
            assertThat(active.map { it.name to it.drinkTypeId }).containsExactly("Water" to DrinkCatalog.WATER_ID)
            assertThat(room.drinkTypeDao().observeActive().first().map { it.id }).containsNoneOf(20L, 26L, 30L)
        } finally {
            room.close()
        }
    }

    @Test
    fun `a fresh install seeds trace alcohol drinks archived and inactive`() {
        DrinkCatalog.TRACE_ALCOHOL_IDS.forEach { id ->
            val args = SeedStatements.drinkTypes()[(id - 1).toInt()].args.toList()
            assertThat(args.takeLast(4)).containsExactly(0, (id - 1).toInt(), 0, 1).inOrder()
        }
    }

    private fun cup(id: Long, name: String, typeId: Long) =
        "INSERT INTO cup (id, orderIndex, name, volumeMl, icon, colorHex, drinkTypeId, hydrationFactor, isArchived) " +
            "VALUES ($id, $id, '$name', 250.0, 'small_water', '#3498db', $typeId, 1.0, 0)"

    private companion object {
        const val DB = "migration-45-test.db"
        const val TYPE = "INSERT INTO drink_type (id, name, icon, colorHex, hydrationFactor, " +
            "caffeineMgPer100ml, isActive, orderIndex, isCustom, isArchived) " +
            "VALUES (?, ?, ?, '#000000', ?, 0.0, ?, ?, 0, ?)"
    }
}
