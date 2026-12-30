package com.wateri.core.model.reminder

enum class ReminderType {
    /** Fixed list of times ([Reminder] rows). */
    STATIC,

    /** Every N minutes between start and end. */
    INTERVAL,

    /** "Smart": checkpoints at target fill percentages, skipped when already reached. */
    WATER_LEVEL,
}
