package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ImportCsvDeduplicationTest {
    private val f = UseCaseFixture()
    private val export = ExportCsvUseCase(f.logs, f.drinkTypes, f.clock)
    private val import = ImportCsvUseCase(f.logs, f.drinkTypes, f.evaluateAchievements, f.scheduler, f.clock)

    private suspend fun seedHistory(count: Int) = repeat(count) { i ->
        f.logs.insert(
            drinkLog(volume = 250.0, at = instantAt("2026-10-21T08:00").plusSeconds(i * 600L), goal = 2_000.0),
        )
    }

    @Test
    fun `importing your own export twice is idempotent`() = runTest {
        seedHistory(11)
        val csv = export()
        assertThat(import(csv)).isEqualTo(CsvImportResult(imported = 0, skippedDuplicates = 11, invalidRows = 0))
        assertThat(import(csv)).isEqualTo(CsvImportResult(imported = 0, skippedDuplicates = 11, invalidRows = 0))
        assertThat(f.logs.rows.value).hasSize(11)
        assertThat(f.scheduler.rescheduleCount).isEqualTo(0)
    }

    @Test
    fun `only rows missing from the history are added`() = runTest {
        seedHistory(11)
        val csv = export()
        f.logs.deleteAll()
        seedHistory(8)
        val result = import(csv)
        assertThat(result).isEqualTo(CsvImportResult(imported = 3, skippedDuplicates = 8, invalidRows = 0))
        assertThat(f.logs.rows.value).hasSize(11)
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `an export into an empty history imports everything once`() = runTest {
        seedHistory(5)
        val csv = export()
        f.logs.deleteAll()
        assertThat(import(csv).imported).isEqualTo(5)
        assertThat(import(csv)).isEqualTo(CsvImportResult(imported = 0, skippedDuplicates = 5, invalidRows = 0))
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `archived rows do not block a re-import and bad lines are counted`() = runTest {
        val id = f.logs.insert(drinkLog(volume = 300.0, at = instantAt("2026-10-21T09:00")))
        val csv = export() + "garbage,line,here,x\n"
        f.logs.archive(id)
        assertThat(import(csv)).isEqualTo(CsvImportResult(imported = 1, skippedDuplicates = 0, invalidRows = 1))
    }

    @Test
    fun `achievements are evaluated once per import`() = runTest {
        seedHistory(3)
        val csv = export()
        f.logs.deleteAll()
        val before = f.achievements.upserts
        import(csv)
        val afterFirst = f.achievements.upserts
        import(csv)
        assertThat(afterFirst).isGreaterThan(before)
        // The no-op re-import evaluates nothing, so it writes nothing.
        assertThat(f.achievements.upserts).isEqualTo(afterFirst)
    }
}
