package com.wateri.core.domain.reminder

import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.model.reminder.ReminderPlaceholders
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Picks a random active message and substitutes `#name #dailygoal #currentpercentage #remaininggoal
 * #requiredpercent` (analysis §1, "Message text"). [formatVolume] lets Android pass its locale-aware formatter.
 */
class ReminderMessageFormatter(
    private val random: Random = Random.Default,
    private val formatVolume: (Milliliters, VolumeUnit) -> String = ::defaultVolumeText,
) {
    /**
     * A random active message's text that still makes sense for the user's progress, or [FALLBACK_TEXT].
     * When [progressPercent] is known, templates with `#requiredpercent` are skipped once progress has reached
     * [requiredPercent] ("You should be at 100 %…" at 238 % reads wrong), and `#remaininggoal` ones once the goal
     * is met (nothing remains).
     */
    fun pickTemplate(
        messages: List<ReminderMessage>,
        progressPercent: Double? = null,
        requiredPercent: Int? = null,
    ): String {
        val active = messages.filter { it.isActive && it.text.isNotBlank() }
            .filterNot {
                progressPercent != null && it.text.containsToken(ReminderPlaceholders.REMAINING_GOAL) &&
                    progressPercent >= FULL_PERCENT
            }
            .filterNot {
                progressPercent != null && requiredPercent != null && progressPercent >= requiredPercent &&
                    it.text.containsToken(ReminderPlaceholders.REQUIRED_PERCENT)
            }
        return if (active.isEmpty()) FALLBACK_TEXT else active[random.nextInt(active.size)].text
    }

    private fun String.containsToken(token: String) = contains(token, ignoreCase = true)

    fun format(
        template: String,
        name: String,
        goal: Milliliters,
        consumed: Milliliters,
        remaining: Milliliters,
        requiredPercent: Int,
        unit: VolumeUnit,
    ): String {
        val currentPercent = if (goal.value <= 0.0) 0 else (consumed / goal * 100.0).roundToInt()
        val values = mapOf(
            ReminderPlaceholders.NAME to name.trim().ifEmpty { DEFAULT_NAME },
            ReminderPlaceholders.DAILY_GOAL to formatVolume(goal, unit),
            ReminderPlaceholders.CURRENT_PERCENTAGE to "$currentPercent%",
            ReminderPlaceholders.REMAINING_GOAL to formatVolume(remaining.coerceAtLeastZero(), unit),
            ReminderPlaceholders.REQUIRED_PERCENT to "$requiredPercent%",
        )
        // Longest token first so a future token sharing a prefix can never be half-replaced.
        return values.entries.sortedByDescending { it.key.length }
            .fold(template) { text, (token, value) -> text.replace(token, value, ignoreCase = true) }
            .trim()
    }

    companion object {
        /** Neutral text: fits any progress, so it is also the fallback when every template is filtered out. */
        const val FALLBACK_TEXT = "Time for another glass of water!"

        private const val FULL_PERCENT = 100.0

        /** Used for `#name` when the profile has no name, so "#name, time to…" still reads naturally. */
        const val DEFAULT_NAME = "Hey"

        fun defaultVolumeText(volume: Milliliters, unit: VolumeUnit): String {
            val amount = volume.toUnit(unit)
            val number = when (unit) {
                VolumeUnit.ML -> amount.roundToInt().toString()
                VolumeUnit.L -> String.format(Locale.ROOT, "%.2f", amount).trimEnd('0').trimEnd('.')
                VolumeUnit.US_OZ, VolumeUnit.UK_OZ -> String.format(Locale.ROOT, "%.1f", amount).removeSuffix(".0")
            }
            return "$number ${unit.symbol}"
        }
    }
}
