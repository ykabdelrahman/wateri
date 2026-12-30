package com.wateri.core.domain.backup

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.testing.TEST_ZONE
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import org.junit.Test

class CsvTest {
    @Test
    fun `exporter escapes commas quotes and skips archived rows`() {
        val logs = listOf(
            drinkLog(volume = 250.5, cupName = "Big, \"blue\" mug", at = instantAt("2026-10-21T07:05"), goal = 2_700.0),
            drinkLog(volume = 100.0, archived = true),
        )
        val csv = CsvExporter.export(logs, mapOf(3L to "Water"), TEST_ZONE)
        assertThat(csv.trimEnd().lines()).containsExactly(
            "date,time,drink,volume_ml,hydrated_ml,cup,goal_ml",
            "2026-10-21,07:05,Water,250.5,250.5,\"Big, \"\"blue\"\" mug\",2700",
        ).inOrder()
    }

    @Test
    fun `importer reads quoted fields and reports bad lines`() {
        val csv = "date,time,drink,volume_ml,hydrated_ml,cup\r\n" +
            "2026-10-21,07:05,Water,250,250,\"Big, mug\"\r\n" +
            "not-a-date,07:05,Water,250,250,x\r\n" +
            "2026-10-21,08:00,Mystery Drink,100,,\n" +
            "2026-10-21,09:00,Beer,500,450,Pint\n"
        val result = CsvImporter.parse(csv, DrinkCatalog.all, TEST_ZONE)
        assertThat(result.skippedLines).containsExactly(3)
        assertThat(result.logs.map { it.cupName }).containsExactly("Big, mug", "Water", "Pint").inOrder()
        val mystery = result.logs[1]
        assertThat(mystery.drinkTypeId).isEqualTo(DrinkCatalog.WATER_ID)
        assertThat(mystery.hydrated.value).isEqualTo(100.0)
        // A retired drink (Beer) in an old export stays history: its own type and factor, nothing re-activated.
        assertThat(result.logs[2].drinkTypeId).isEqualTo(16L)
        assertThat(result.logs[2].hydrationFactor.value).isWithin(1e-9).of(0.9)
        assertThat(result.logs[0].loggedAt).isEqualTo(instantAt("2026-10-21T07:05"))
    }

    @Test
    fun `parser handles quoted newlines and a missing trailing newline`() {
        val records = CsvFormat.parse("a,\"b\nc\",d\ne,f")
        assertThat(records).containsExactly(listOf("a", "b\nc", "d"), listOf("e", "f")).inOrder()
    }

    @Test
    fun `importer reads the optional goal column and tolerates its absence`() {
        val csv = "date,time,drink,volume_ml,hydrated_ml,cup,goal_ml\n" +
            "2026-10-21,07:05,Water,250,250,Glass,2700\n" +
            "2026-10-21,08:05,Water,250,250,Glass,\n" +
            "2026-10-21,09:05,Water,250,250,Glass\n"
        val logs = CsvImporter.parse(csv, DrinkCatalog.all, TEST_ZONE).logs
        assertThat(logs.map { it.goalAtLog?.value }).containsExactly(2_700.0, null, null).inOrder()
    }
}
