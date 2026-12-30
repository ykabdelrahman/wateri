package com.wateri.core.domain.time

import com.google.common.truth.Truth.assertThat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Test

class DayWindowTest {
    private val zone = ZoneId.of("Africa/Cairo")

    private fun at(text: String): Instant = LocalDateTime.parse(text).atZone(zone).toInstant()

    @Test
    fun `midnight day start spans the calendar day`() {
        val window = DayWindow.of(at("2026-10-21T15:00"), LocalTime.MIDNIGHT, zone)
        assertThat(window.start).isEqualTo(at("2026-10-21T00:00"))
        assertThat(window.endInclusive).isEqualTo(at("2026-10-22T00:00").minusNanos(1))
    }

    @Test
    fun `before a late day start the window belongs to yesterday`() {
        val start = LocalTime.of(3, 0)
        assertThat(DayWindow.dayOf(at("2026-10-21T02:59"), start, zone)).isEqualTo(LocalDate.of(2026, 10, 20))
        assertThat(DayWindow.dayOf(at("2026-10-21T03:00"), start, zone)).isEqualTo(LocalDate.of(2026, 10, 21))
        val window = DayWindow.of(at("2026-10-21T01:00"), start, zone)
        assertThat(window.start).isEqualTo(at("2026-10-20T03:00"))
        assertThat(window.endInclusive).isEqualTo(at("2026-10-21T03:00").minusNanos(1))
    }

    @Test
    fun `forDay and nextStart agree`() {
        val day = LocalDate.of(2026, 10, 21)
        val start = LocalTime.of(5, 30)
        assertThat(DayWindow.forDay(day, start, zone).start).isEqualTo(at("2026-10-21T05:30"))
        assertThat(DayWindow.nextStart(at("2026-10-21T06:00"), start, zone)).isEqualTo(at("2026-10-22T05:30"))
    }

    @Test
    fun `window contains instants of its day only`() {
        val window = DayWindow.forDay(LocalDate.of(2026, 10, 21), LocalTime.MIDNIGHT, zone)
        assertThat(at("2026-10-21T23:59:59") in window).isTrue()
        assertThat(at("2026-10-22T00:00") in window).isFalse()
    }
}
