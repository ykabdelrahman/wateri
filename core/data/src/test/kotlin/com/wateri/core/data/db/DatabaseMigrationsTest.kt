package com.wateri.core.data.db

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DatabaseMigrationsTest {
    @Test
    fun `every version step up to the current one has a migration`() {
        val steps = DatabaseMigrations.ALL.map { it.startVersion to it.endVersion }
        assertThat(steps).containsExactlyElementsIn((1 until WateriDatabase.VERSION).map { it to it + 1 }).inOrder()
    }

    @Test
    fun `v2 adds a nullable goal column to drink_log`() {
        assertThat(DatabaseMigrations.SQL_1_2).isEqualTo("ALTER TABLE `drink_log` ADD COLUMN `goalAtLogMl` REAL")
    }

    @Test
    fun `v3 adds a not-null archived flag to drink_type that defaults to false`() {
        assertThat(DatabaseMigrations.SQL_2_3)
            .isEqualTo("ALTER TABLE `drink_type` ADD COLUMN `isArchived` INTEGER NOT NULL DEFAULT 0")
    }

    @Test
    fun `v4 keeps its frozen alcohol list and v5 retires only the trace alcohol drinks`() {
        val v4 = "16,17,18,47,48,49,50,51,52,53,54,55,58"
        assertThat(DatabaseMigrations.SQL_3_4[0]).endsWith("`id` IN ($v4)")
        assertThat(DatabaseMigrations.SQL_3_4[2]).endsWith("`drinkTypeId` IN ($v4)")
        assertThat(DatabaseMigrations.SQL_4_5[0]).endsWith("`id` IN (20,26,30)")
        assertThat(DatabaseMigrations.SQL_4_5[1]).endsWith("`drinkTypeId` IN (20,26,30)")
    }
}
