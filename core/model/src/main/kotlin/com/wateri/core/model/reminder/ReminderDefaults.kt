package com.wateri.core.model.reminder

import java.time.LocalTime

/** Seed data matching the original app's defaults (analysis §1). */
object ReminderDefaults {
    /** Enabled static slots. */
    val STATIC_TIMES: List<LocalTime> = listOf(
        LocalTime.of(8, 0),
        LocalTime.of(9, 30),
        LocalTime.of(11, 0),
        LocalTime.of(12, 30),
        LocalTime.of(14, 0),
        LocalTime.of(15, 30),
        LocalTime.of(17, 0),
        LocalTime.of(18, 30),
    )

    /** Visible but disabled static slots. */
    val DISABLED_STATIC_TIMES: List<LocalTime> = listOf(
        LocalTime.of(0, 30),
        LocalTime.of(2, 0),
        LocalTime.of(3, 30),
        LocalTime.of(5, 0),
        LocalTime.of(6, 30),
        LocalTime.of(20, 0),
        LocalTime.of(21, 30),
        LocalTime.of(23, 0),
    )

    val MESSAGES: List<ReminderMessage> = listOf(
        ReminderMessage(id = 1, text = "${ReminderPlaceholders.NAME}, time to drink more water!"),
        ReminderMessage(id = 2, text = "Time for another glass of water!"),
        ReminderMessage(id = 3, text = "Have some water to stay hydrated!"),
        ReminderMessage(
            id = 4,
            text = "You should be at ${ReminderPlaceholders.REQUIRED_PERCENT} of your daily hydration goal, " +
                "so you need to hydrate.",
        ),
    )
}
