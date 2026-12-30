package com.wateri.feature.log

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** A log can't be in the future: the date stops at today, and on today the time stops at now. */
object LogTimeClamp {
    fun clamp(date: LocalDate, time: LocalTime, now: LocalDateTime): Pair<LocalDate, LocalTime> {
        val day = minOf(date, now.toLocalDate())
        val clock = if (day == now.toLocalDate()) minOf(time, now.toLocalTime().withSecond(0).withNano(0)) else time
        return day to clock
    }
}
