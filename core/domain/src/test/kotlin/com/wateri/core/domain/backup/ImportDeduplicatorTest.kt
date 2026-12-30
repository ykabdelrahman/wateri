package com.wateri.core.domain.backup

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import org.junit.Test

class ImportDeduplicatorTest {
    private val base = drinkLog(id = 1, volume = 250.0, at = instantAt("2026-10-21T08:15:00"))

    @Test
    fun `same minute type and volume is a duplicate regardless of seconds and ids`() {
        val incoming = base.copy(id = 0, loggedAt = instantAt("2026-10-21T08:15:59"), cupName = "Other name")
        assertThat(
            ImportDeduplicator.split(listOf(base), listOf(incoming)),
        ).isEqualTo(ImportDeduplicator.Split(emptyList(), 1))
    }

    @Test
    fun `a different minute type or volume is new`() {
        val incoming = listOf(
            base.copy(id = 0, loggedAt = instantAt("2026-10-21T08:16:00")),
            base.copy(id = 0, drinkTypeId = 1),
            base.copy(id = 0, volume = com.wateri.core.model.unit.Milliliters(251.0)),
        )
        assertThat(ImportDeduplicator.split(listOf(base), incoming).fresh).hasSize(3)
    }

    @Test
    fun `matching is one to one`() {
        val twice = listOf(base.copy(id = 0), base.copy(id = 0))
        assertThat(
            ImportDeduplicator.split(listOf(base), twice),
        ).isEqualTo(ImportDeduplicator.Split(listOf(base.copy(id = 0)), 1))
        assertThat(ImportDeduplicator.split(listOf(base, base.copy(id = 2)), twice).duplicates).isEqualTo(2)
    }

    @Test
    fun `archived history never matches`() {
        val split = ImportDeduplicator.split(listOf(base.copy(isArchived = true)), listOf(base.copy(id = 0)))
        assertThat(split.duplicates).isEqualTo(0)
    }
}
