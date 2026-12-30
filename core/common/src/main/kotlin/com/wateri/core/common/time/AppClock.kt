package com.wateri.core.common.time

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** Injectable source of the current time; fake it in tests. */
interface AppClock {
    fun now(): Instant

    fun zone(): ZoneId

    fun nowZoned(): ZonedDateTime = now().atZone(zone())

    fun today(): LocalDate = nowZoned().toLocalDate()
}
