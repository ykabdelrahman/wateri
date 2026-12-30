package com.wateri.core.model.reminder

/** Tokens substituted into reminder message text at notification time. */
object ReminderPlaceholders {
    const val NAME = "#name"
    const val DAILY_GOAL = "#dailygoal"
    const val CURRENT_PERCENTAGE = "#currentpercentage"
    const val REMAINING_GOAL = "#remaininggoal"
    const val REQUIRED_PERCENT = "#requiredpercent"

    val ALL = listOf(NAME, DAILY_GOAL, CURRENT_PERCENTAGE, REMAINING_GOAL, REQUIRED_PERCENT)
}
