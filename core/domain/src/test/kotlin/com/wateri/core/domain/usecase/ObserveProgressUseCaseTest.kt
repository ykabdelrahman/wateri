package com.wateri.core.domain.usecase

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.unit.ml
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ObserveProgressUseCaseTest {
    private val f = UseCaseFixture()
    private val today = ObserveTodayProgressUseCase(f.logs, f.profiles, f.clock)
    private val history = ObserveHistoryUseCase(f.logs, f.profiles, f.clock)

    @Test
    fun `today progress updates on logs and goal changes`() = runTest {
        today().test {
            assertThat(awaitItem().total).isEqualTo(0.ml)
            f.logs.insert(drinkLog(volume = 500.0, at = instantAt("2026-10-21T09:00")))
            val afterLog = awaitItem()
            assertThat(afterLog.total).isEqualTo(500.ml)
            assertThat(afterLog.percent).isEqualTo(25.0)
            assertThat(afterLog.remaining).isEqualTo(1_500.ml)
            f.profiles.update { it.copy(goal = 1_000.ml) }
            assertThat(awaitItem().percent).isEqualTo(50.0)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `today excludes yesterday and respects day start`() = runTest {
        f.logs.insert(drinkLog(volume = 300.0, at = instantAt("2026-10-21T02:00")))
        assertThat(today().first().total).isEqualTo(300.ml)
        f.profiles.update { it.copy(dayStartAt = LocalTime.of(3, 0)) }
        assertThat(today().first().total).isEqualTo(0.ml)
    }

    @Test
    fun `history fills empty days and summarises the range`() = runTest {
        f.logs.insert(drinkLog(volume = 2_000.0, at = instantAt("2026-10-19T09:00")))
        f.logs.insert(drinkLog(volume = 500.0, factor = 0.9, drinkTypeId = 1, at = instantAt("2026-10-21T09:00")))
        f.logs.insert(drinkLog(volume = 999.0, at = instantAt("2026-10-21T10:00"), archived = true))
        val range = HistoryRange.week(LocalDate.of(2026, 10, 21), DayOfWeek.SUNDAY)
        val summary = history(range).first()
        assertThat(range.from).isEqualTo(LocalDate.of(2026, 10, 18))
        assertThat(summary.days).hasSize(7)
        assertThat(summary.days.map { it.total.value }).isEqualTo(listOf(0.0, 2_000.0, 0.0, 450.0, 0.0, 0.0, 0.0))
        assertThat(summary.total).isEqualTo(2_450.ml)
        assertThat(summary.goalDays).isEqualTo(1)
        // Average over the four elapsed days (Sun..Wed), not the future ones.
        assertThat(summary.dailyAverage.value).isWithin(1e-9).of(2_450.0 / 4)
        assertThat(summary.byDrinkType.mapValues { it.value.value }).containsExactly(3L, 2_000.0, 1L, 450.0)
        assertThat(summary.logs).hasSize(2)
    }

    @Test
    fun `history ranges cover month and year`() {
        val d = LocalDate.of(2026, 2, 10)
        assertThat(HistoryRange.month(d)).isEqualTo(HistoryRange(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)))
        assertThat(HistoryRange.year(d).days).hasSize(365)
        assertThat(HistoryRange.day(d).days).containsExactly(d)
    }
}
