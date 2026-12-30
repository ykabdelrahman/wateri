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

/** v3 → v4: alcohol retired, factors capped, never zero active cups, history untouched (Robolectric SQLite). */
@RunWith(AndroidJUnit4::class)
class DatabaseMigration34Test {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), WateriDatabase::class.java)

    /** A v3 install seeded the old way: Beer active, Milk at 1.2, and the cups given in [cups]. */
    private fun SupportSQLiteDatabase.seedV3(cups: List<String>) {
        execSQL(OLD_TYPE, arrayOf<Any>(16, "Beer", "small_beer", 0.9, 1, 15))
        execSQL(OLD_TYPE, arrayOf<Any>(11, "Milk", "small_milk", 1.2, 1, 10))
        execSQL(OLD_TYPE, arrayOf<Any>(3, "Water", "small_water", 1.0, 1, 2))
        execSQL(
            "INSERT INTO drink_type (id, name, icon, colorHex, hydrationFactor, caffeineMgPer100ml, isActive, " +
                "orderIndex, isCustom, isArchived) VALUES (70, 'Kale juice', 'glass', '#00AA00', 1.3, 0.0, 1, 60, 1, 0)",
        )
        cups.forEach(::execSQL)
        execSQL(
            "INSERT INTO drink_log (loggedAt, volumeMl, hydratedMl, drinkTypeId, cupName, cupIcon, cupColorHex, " +
                "hydrationFactor, source, notes, isArchived, goalAtLogMl) VALUES (1000, 500.0, 450.0, 16, 'Pint', " +
                "'small_beer', '#e0a811', 0.9, 'APP', NULL, 0, 2000.0)",
        )
    }

    private fun migrate(): SupportSQLiteDatabase = helper.runMigrationsAndValidate(DB, 4, true, *DatabaseMigrations.ALL)

    @Test
    fun `retired types are archived and factors above one are capped`() {
        helper.createDatabase(DB, 3).use { it.seedV3(listOf(cup(1, "Glass", 3, 1.0), cup(2, "Milk", 11, 1.2))) }

        migrate().use { db ->
            db.query("SELECT id, isActive, isArchived, hydrationFactor FROM drink_type ORDER BY id").use { c ->
                val rows = buildMap {
                    while (c.moveToNext()) put(c.getLong(0), Triple(c.getInt(1), c.getInt(2), c.getDouble(3)))
                }
                assertThat(rows[16]).isEqualTo(Triple(0, 1, 0.9))
                assertThat(rows[11]).isEqualTo(Triple(1, 0, 1.0))
                assertThat(rows[3]).isEqualTo(Triple(1, 0, 1.0))
                assertThat(rows[70]).isEqualTo(Triple(1, 0, 1.0))
            }
            db.query("SELECT hydrationFactor FROM cup WHERE id = 2").use { c ->
                c.moveToFirst()
                assertThat(c.getDouble(0)).isEqualTo(1.0)
            }
        }
    }

    @Test
    fun `cups on retired drinks are archived and logs keep their history`() {
        helper.createDatabase(DB, 3).use { it.seedV3(listOf(cup(1, "Glass", 3, 1.0), cup(2, "Pint", 16, 0.9))) }

        migrate().use { db ->
            db.query("SELECT id, isArchived FROM cup ORDER BY id").use { c ->
                val rows = buildMap { while (c.moveToNext()) put(c.getLong(0), c.getInt(1)) }
                assertThat(rows).containsExactly(1L, 0, 2L, 1)
            }
            db.query("SELECT drinkTypeId, hydratedMl, hydrationFactor, cupName FROM drink_log").use { c ->
                c.moveToFirst()
                assertThat(c.getLong(0)).isEqualTo(16L)
                assertThat(c.getDouble(1)).isEqualTo(450.0)
                assertThat(c.getDouble(2)).isEqualTo(0.9)
                assertThat(c.getString(3)).isEqualTo("Pint")
            }
        }
    }

    @Test
    fun `a user whose only cup was alcohol gets a Water cup`() = runTest {
        helper.createDatabase(DB, 3).use { it.seedV3(listOf(cup(1, "Pint", 16, 0.9))) }
        migrate().close()

        val room = Room.databaseBuilder(ApplicationProvider.getApplicationContext(), WateriDatabase::class.java, DB)
            .addMigrations(*DatabaseMigrations.ALL)
            .allowMainThreadQueries()
            .build()
        try {
            val active = room.cupDao().getActive()
            assertThat(active.map { it.name to it.drinkTypeId }).containsExactly("Water" to DrinkCatalog.WATER_ID)
            assertThat(active.single().hydrationFactor).isEqualTo(1.0)
            assertThat(room.drinkTypeDao().observeActive().first().map { it.id }).doesNotContain(16L)
        } finally {
            room.close()
        }
    }

    @Test
    fun `a fresh install seeds retired drinks archived and inactive`() {
        val beer = SeedStatements.drinkTypes()[15].args.toList()
        assertThat(beer[1]).isEqualTo("Beer")
        assertThat(beer.takeLast(4)).containsExactly(0, 15, 0, 1).inOrder()
    }

    private fun cup(id: Long, name: String, typeId: Long, factor: Double) =
        "INSERT INTO cup (id, orderIndex, name, volumeMl, icon, colorHex, drinkTypeId, hydrationFactor, isArchived) " +
            "VALUES ($id, $id, '$name', 250.0, 'small_water', '#3498db', $typeId, $factor, 0)"

    private companion object {
        const val DB = "migration-34-test.db"
        const val OLD_TYPE = "INSERT INTO drink_type (id, name, icon, colorHex, hydrationFactor, " +
            "caffeineMgPer100ml, isActive, orderIndex, isCustom, isArchived) " +
            "VALUES (?, ?, ?, '#000000', ?, 0.0, ?, ?, 0, 0)"
    }
}
