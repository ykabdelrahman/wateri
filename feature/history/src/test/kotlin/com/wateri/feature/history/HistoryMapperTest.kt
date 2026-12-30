package com.wateri.feature.history

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.usecase.DaySummary
import com.wateri.core.domain.usecase.HistoryRange
import com.wateri.core.domain.usecase.HistorySummary
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.history.chart.ChartScale
import java.time.LocalDate
import org.junit.Test

class HistoryMapperTest {
    private val day = LocalDate.of(2026, 10, 21)

    private fun summary(byType: Map<Long, Double>) = HistorySummary(
        range = HistoryRange.day(day),
        days = listOf(DaySummary(day, Milliliters.ZERO, GOAL, 0.0, emptyList())),
        total = Milliliters(byType.values.sum()),
        dailyAverage = Milliliters.ZERO,
        goalDays = 0,
        byDrinkType = byType.mapValues { Milliliters(it.value) },
    )

    @Test
    fun `donut keeps the largest types and folds the tail into Other`() {
        val types = (1L..7L).associateWith { drinkType(it, "Type $it") }
        val slices = HistoryMapper.slices(
            summary(mapOf(1L to 100.0, 2L to 700.0, 3L to 50.0, 4L to 300.0, 5L to 200.0, 6L to 150.0, 7L to 0.0)),
            types,
        )

        assertThat(slices.map { it.typeId }).containsExactly(2L, 4L, 5L, 6L, null).inOrder()
        assertThat(slices.last().amount).isEqualTo(Milliliters(150.0))
        assertThat(slices.sumOf { it.fraction.toDouble() }).isWithin(1e-6).of(1.0)
    }

    @Test
    fun `five or fewer types need no Other slice and nothing logged gives no donut`() {
        val types = (1L..5L).associateWith { drinkType(it, "Type $it") }
        assertThat(HistoryMapper.slices(summary((1L..5L).associateWith { 10.0 }), types)).hasSize(5)
        assertThat(HistoryMapper.slices(summary(emptyMap()), types)).isEmpty()
    }

    @Test
    fun `best streak is the longest run of goal days`() {
        assertThat(HistoryMapper.bestStreak(listOf(true, true, false, true, true, true, false))).isEqualTo(3)
        assertThat(HistoryMapper.bestStreak(listOf(false, false))).isEqualTo(0)
        assertThat(HistoryMapper.bestStreak(emptyList())).isEqualTo(0)
    }

    @Test
    fun `chart scale rounds the axis up to clean ticks`() {
        assertThat(ChartScale.nice(2_970.0).ticks).containsExactly(0.0, 1_000.0, 2_000.0, 3_000.0).inOrder()
        assertThat(ChartScale.nice(920.0).ticks).containsExactly(0.0, 500.0, 1_000.0).inOrder()
        assertThat(ChartScale.nice(3.1).top).isEqualTo(4.0)
        assertThat(ChartScale.nice(0.0, fallback = 1_000.0).top).isEqualTo(1_000.0)
        assertThat(ChartScale.nice(2_000.0).fraction(500.0)).isEqualTo(0.25f)
    }

    @Test
    fun `tracking starts at the earlier of first use and the oldest log in range`() {
        val range = HistoryRange(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31))
        val days = range.days.map { date ->
            val logs = if (date.dayOfMonth == 10) listOf(log(1, "2026-10-10T09:00:00Z", 300.0)) else emptyList()
            DaySummary(date, Milliliters.ZERO, GOAL, 0.0, logs)
        }
        val summary = HistorySummary(range, days, Milliliters(300.0), Milliliters.ZERO, 0, emptyMap())

        assertThat(
            HistoryMapper.trackingStart(LocalDate.of(2026, 10, 15), summary),
        ).isEqualTo(LocalDate.of(2026, 10, 10))
        assertThat(HistoryMapper.trackingStart(LocalDate.of(2026, 10, 5), summary)).isEqualTo(LocalDate.of(2026, 10, 5))
        assertThat(HistoryMapper.trackingStart(null, summary)).isEqualTo(LocalDate.of(2026, 10, 10))
        val empty = summary.copy(days = days.map { it.copy(logs = emptyList()) })
        assertThat(HistoryMapper.trackingStart(null, empty)).isNull()
    }

    @Test
    fun `a day counts from the tracking start up to today`() {
        val today = LocalDate.of(2026, 10, 22)
        val start = LocalDate.of(2026, 10, 16)
        assertThat(LocalDate.of(2026, 10, 15).isCounted(start, today)).isFalse()
        assertThat(start.isCounted(start, today)).isTrue()
        assertThat(today.isCounted(start, today)).isTrue()
        assertThat(today.plusDays(1).isCounted(start, today)).isFalse()
        assertThat(LocalDate.of(2026, 1, 1).isCounted(null, today)).isTrue()
    }
}
