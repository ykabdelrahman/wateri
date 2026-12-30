package com.wateri.core.domain.reminder

import java.time.Instant
import java.time.LocalDate

/**
 * One reminder alarm. [id] is the PendingIntent request code (stable per slot), [day] the app day whose plan
 * produced it (the gate checks its weekday), [checkpointPercent] is set for WATER_LEVEL checkpoints only.
 */
data class PlannedReminder(val id: Int, val at: Instant, val checkpointPercent: Int? = null, val day: LocalDate)
