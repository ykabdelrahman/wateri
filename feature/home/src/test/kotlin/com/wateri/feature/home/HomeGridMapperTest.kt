package com.wateri.feature.home

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Test

class HomeGridMapperTest {
    private val zone = ZoneId.of("Africa/Cairo")

    private fun log(id: Long, at: String, ml: Double, factor: Double = 1.0, name: String = "Water") = DrinkLog(
        id = id,
        loggedAt = Instant.parse(at),
        volume = Milliliters(ml),
        hydrated = Milliliters(ml * factor),
        drinkTypeId = 3,
        cupName = name,
        cupIcon = "glass",
        cupColorHex = "#3498db",
        hydrationFactor = HydrationFactor(factor),
        source = DrinkLogSource.APP,
    )

    @Test
    fun `logs are newest first with local time and share of the goal`() {
        val progress = DailyProgress.of(
            listOf(
                log(1, "2026-10-21T06:00:00Z", 500.0),
                log(2, "2026-10-21T09:30:00Z", 300.0, factor = 0.9, name = "Coffee"),
            ),
            Milliliters(2_700.0),
        )
        val grid = HomeGridMapper.map(progress, DefaultCups.all, zone)
        assertThat(grid.logs.map { it.id }).containsExactly(2L, 1L).inOrder()
        val coffee = grid.logs.first()
        assertThat(coffee.name).isEqualTo("Coffee")
        assertThat(coffee.volume).isEqualTo(Milliliters(300.0))
        assertThat(coffee.hydrated.value).isWithin(1e-9).of(270.0)
        assertThat(grid.anyCountsDifferently).isTrue()
        assertThat(coffee.time).isEqualTo(LocalTime.of(12, 30))
        assertThat(coffee.goalPercent).isEqualTo(10)
        assertThat(grid.logs.last().goalPercent).isEqualTo(19)
    }

    @Test
    fun `every active cup is a tile, in My Cups order`() {
        val cups = DefaultCups.all.reversed() + DefaultCups.all.first().copy(id = 9, orderIndex = 9) +
            DefaultCups.all.first().copy(id = 10, orderIndex = 10, isArchived = true)
        val grid = HomeGridMapper.map(DailyProgress.of(emptyList(), Milliliters(2_000.0)), cups, zone)
        assertThat(grid.cups.map { it.id }).containsExactly(1L, 2L, 3L, 4L, 9L).inOrder()
        assertThat(grid.logs).isEmpty()
    }

    @Test
    fun `a zero goal shows zero percent`() {
        val progress = DailyProgress.of(listOf(log(1, "2026-10-21T06:00:00Z", 250.0)), Milliliters.ZERO)
        assertThat(HomeGridMapper.map(progress, emptyList(), zone).logs.single().goalPercent).isEqualTo(0)
    }
}
