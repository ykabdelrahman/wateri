package com.wateri.core.notifications.diagnostics

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Diagnostics tag for everything in the reminder pipeline. */
internal const val REMINDERS = "Reminders"

/** Local wall-clock time with offset, to the second: `2026-10-24T09:30+02:00`. */
internal fun Instant.forLog(zone: ZoneId): String =
    atZone(zone).truncatedTo(ChronoUnit.SECONDS).toOffsetDateTime().toString()
