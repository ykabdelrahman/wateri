package com.wateri.core.model.reminder

import java.time.LocalTime

/** A static reminder slot. [isDefault] marks the seeded slots (vs. user-added ones). */
data class Reminder(val id: Long, val timeOfDay: LocalTime, val isEnabled: Boolean, val isDefault: Boolean)
