package com.wateri.core.domain.reminder

import com.wateri.core.domain.testing.TEST_ZONE
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.reminder.Reminder
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** Wednesday. */
val WEDNESDAY: LocalDate = LocalDate.of(2026, 10, 21)

fun time(text: String): LocalTime = LocalTime.parse(text)

fun staticReminder(id: Long, at: String, enabled: Boolean = true) =
    Reminder(id = id, timeOfDay = time(at), isEnabled = enabled, isDefault = true)

fun planned(at: String = "2026-10-21T10:00", id: Int = 1, checkpointPercent: Int? = null, day: LocalDate = WEDNESDAY) =
    PlannedReminder(id = id, at = instantAt(at), checkpointPercent = checkpointPercent, day = day)

fun List<PlannedReminder>.localTimes(): List<String> = map { it.at.atZone(TEST_ZONE).toLocalDateTime().toString() }

fun Instant.local(): String = atZone(TEST_ZONE).toLocalDateTime().toString()
