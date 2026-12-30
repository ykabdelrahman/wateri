package com.wateri.core.data.db

import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.db.seed.SeedStatements
import org.junit.Test

class SeedStatementsTest {
    @Test
    fun `seeds 59 drink types 4 cups and 16 reminder slots`() {
        assertThat(SeedStatements.drinkTypes()).hasSize(59)
        assertThat(SeedStatements.cups()).hasSize(4)
        assertThat(SeedStatements.reminders()).hasSize(16)
        assertThat(SeedStatements.all()).hasSize(79)
    }

    @Test
    fun `placeholders match arguments and tables match entities`() {
        SeedStatements.all().forEach { statement ->
            assertThat(statement.sql.count { it == '?' }).isEqualTo(statement.args.size)
            assertThat(statement.sql).startsWith("INSERT OR IGNORE INTO `")
        }
        assertThat(SeedStatements.drinkTypes().first().sql).contains("`drink_type`")
        assertThat(SeedStatements.cups().first().sql).contains("`cup`")
        assertThat(SeedStatements.reminders().first().sql).contains("`reminder`")
    }

    @Test
    fun `reminder slots are sorted with 8 enabled`() {
        val rows = SeedStatements.reminders().map { it.args }
        assertThat(rows.map { it[0] as Int }).isInOrder()
        assertThat(rows.count { it[1] == 1 }).isEqualTo(8)
        assertThat(rows.first()[0]).isEqualTo(30 * 60)
        assertThat(rows.all { it[2] == 1 }).isTrue()
    }

    @Test
    fun `water cup row carries the original defaults`() {
        val water = SeedStatements.cups().first().args
        assertThat(water.toList())
            .containsExactly(1L, 0, "Water", 250.0, "small_water", "#3498db", 3L, 1.0, 0)
            .inOrder()
    }
}
