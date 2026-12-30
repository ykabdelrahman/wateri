package com.wateri.core.domain.time

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * "App day" boundaries. A day starts at `Profile.dayStartAt` local time and lasts until the next day's start,
 * so with a 03:00 start, 01:00 on Oct 21 still belongs to Oct 20.
 */
object DayWindow {
    /** The window containing [now]: start inclusive, end = next start minus 1 ns. */
    fun of(now: Instant, dayStartAt: LocalTime, zone: ZoneId): ClosedRange<Instant> =
        forDay(dayOf(now, dayStartAt, zone), dayStartAt, zone)

    fun forDay(day: LocalDate, dayStartAt: LocalTime, zone: ZoneId): ClosedRange<Instant> =
        startOf(day, dayStartAt, zone)..startOf(day.plusDays(1), dayStartAt, zone).minusNanos(1)

    /** The app day that [instant] falls into. */
    fun dayOf(instant: Instant, dayStartAt: LocalTime, zone: ZoneId): LocalDate =
        instant.atZone(zone).toLocalDateTime().minusNanos(dayStartAt.toNanoOfDay()).toLocalDate()

    fun startOf(day: LocalDate, dayStartAt: LocalTime, zone: ZoneId): Instant =
        day.atTime(dayStartAt).atZone(zone).toInstant()

    /** Start of the day after the one containing [now] (when the day-reset alarm fires). */
    fun nextStart(now: Instant, dayStartAt: LocalTime, zone: ZoneId): Instant =
        startOf(dayOf(now, dayStartAt, zone).plusDays(1), dayStartAt, zone)
}
