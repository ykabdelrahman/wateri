package com.wateri.core.domain.reminder

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.reminder.ReminderDefaults
import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.ml
import kotlin.random.Random
import org.junit.Test

class ReminderMessageFormatterTest {
    private val formatter = ReminderMessageFormatter(Random(7))

    private fun format(
        template: String,
        name: String = "Sam",
        unit: VolumeUnit = VolumeUnit.ML,
        consumed: Int = 900,
        requiredPercent: Int = 50,
    ) = formatter.format(
        template = template,
        name = name,
        goal = 2_400.ml,
        consumed = consumed.ml,
        remaining = (2_400 - consumed).ml,
        requiredPercent = requiredPercent,
        unit = unit,
    )

    @Test
    fun `replaces every placeholder`() {
        val text = format("#name: #currentpercentage of #dailygoal, #remaininggoal left, aim #requiredpercent")
        assertThat(text).isEqualTo("Sam: 38% of 2400 ml, 1500 ml left, aim 50%")
    }

    @Test
    fun `default messages render`() {
        val rendered = ReminderDefaults.MESSAGES.map { format(it.text) }
        assertThat(rendered).containsExactly(
            "Sam, time to drink more water!",
            "Time for another glass of water!",
            "Have some water to stay hydrated!",
            "You should be at 50% of your daily hydration goal, so you need to hydrate.",
        ).inOrder()
    }

    @Test
    fun `placeholders are case-insensitive and may repeat`() {
        assertThat(format("#NAME #name")).isEqualTo("Sam Sam")
    }

    @Test
    fun `blank name falls back to a greeting`() {
        assertThat(format("#name, drink!", name = "  ")).isEqualTo("Hey, drink!")
    }

    @Test
    fun `volumes use the profile unit`() {
        assertThat(format("#dailygoal / #remaininggoal", unit = VolumeUnit.L)).isEqualTo("2.4 L / 1.5 L")
        assertThat(format("#dailygoal", unit = VolumeUnit.US_OZ)).isEqualTo("81.2 oz")
    }

    @Test
    fun `remaining never goes negative`() {
        val text = formatter.format("#remaininggoal", "Sam", 2_000.ml, 2_500.ml, (-500).ml, 100, VolumeUnit.ML)
        assertThat(text).isEqualTo("0 ml")
    }

    @Test
    fun `zero goal shows zero percent`() {
        val text = formatter.format("#currentpercentage", "Sam", 0.ml, 300.ml, 0.ml, 0, VolumeUnit.ML)
        assertThat(text).isEqualTo("0%")
    }

    @Test
    fun `custom volume formatter is used`() {
        val custom = ReminderMessageFormatter(formatVolume = { v, _ -> "<${v.value.toInt()}>" })
        assertThat(custom.format("#dailygoal", "Sam", 2_000.ml, 0.ml, 2_000.ml, 0, VolumeUnit.ML)).isEqualTo("<2000>")
    }

    @Test
    fun `picks only active messages`() {
        val messages = listOf(
            ReminderMessage(1, "inactive", isActive = false),
            ReminderMessage(2, "active"),
            ReminderMessage(3, "  "),
        )
        repeat(20) { assertThat(formatter.pickTemplate(messages)).isEqualTo("active") }
    }

    @Test
    fun `random pick covers all active messages`() {
        val picked = (1..200).map { formatter.pickTemplate(ReminderDefaults.MESSAGES) }.toSet()
        assertThat(picked).isEqualTo(ReminderDefaults.MESSAGES.map { it.text }.toSet())
    }

    @Test
    fun `seeded random is deterministic`() {
        val a = ReminderMessageFormatter(Random(1))
        val b = ReminderMessageFormatter(Random(1))
        repeat(10) {
            assertThat(a.pickTemplate(ReminderDefaults.MESSAGES)).isEqualTo(b.pickTemplate(ReminderDefaults.MESSAGES))
        }
    }

    @Test
    fun `no active message falls back`() {
        val none = listOf(ReminderMessage(1, "x", isActive = false))
        assertThat(formatter.pickTemplate(none)).isEqualTo(ReminderMessageFormatter.FALLBACK_TEXT)
        assertThat(formatter.pickTemplate(emptyList())).isEqualTo(ReminderMessageFormatter.FALLBACK_TEXT)
    }
    private val paceMessage = ReminderMessage(10, "You should be at #requiredpercent, drink up.")
    private val remainingMessage = ReminderMessage(11, "#remaininggoal to go!")
    private val neutralMessage = ReminderMessage(12, "Sip some water.")

    @Test
    fun `pace templates are skipped once progress reaches the required percent`() {
        val messages = listOf(paceMessage, neutralMessage)
        repeat(20) {
            assertThat(
                formatter.pickTemplate(messages, progressPercent = 238.0, requiredPercent = 100),
            ).isEqualTo("Sip some water.")
        }
        repeat(20) {
            assertThat(
                formatter.pickTemplate(messages, progressPercent = 60.0, requiredPercent = 60),
            ).isEqualTo("Sip some water.")
        }
    }

    @Test
    fun `pace templates stay while behind the required percent`() {
        val picked = (1..100).map { formatter.pickTemplate(listOf(paceMessage, neutralMessage), 40.0, 60) }.toSet()
        assertThat(picked).containsExactly(paceMessage.text, neutralMessage.text)
    }

    @Test
    fun `remaining templates are skipped once the goal is met`() {
        val messages = listOf(remainingMessage, neutralMessage)
        repeat(20) {
            assertThat(
                formatter.pickTemplate(messages, progressPercent = 100.0, requiredPercent = 100),
            ).isEqualTo("Sip some water.")
        }
        val before = (1..100).map {
            formatter.pickTemplate(messages, progressPercent = 99.0, requiredPercent = 100)
        }.toSet()
        assertThat(before).containsExactly(remainingMessage.text, neutralMessage.text)
    }

    @Test
    fun `placeholder match is case-insensitive`() {
        val shouting = ReminderMessage(13, "Be at #REQUIREDPERCENT now")
        assertThat(formatter.pickTemplate(listOf(shouting), progressPercent = 80.0, requiredPercent = 50))
            .isEqualTo(ReminderMessageFormatter.FALLBACK_TEXT)
    }

    @Test
    fun `falls back to the neutral text when every template is filtered out`() {
        val text = formatter.pickTemplate(
            listOf(paceMessage, remainingMessage),
            progressPercent = 238.0,
            requiredPercent = 100,
        )
        assertThat(text).isEqualTo(ReminderMessageFormatter.FALLBACK_TEXT)
    }

    @Test
    fun `default messages at 238 percent never pick the pace message`() {
        val picked = (1..200).map { formatter.pickTemplate(ReminderDefaults.MESSAGES, 238.0, 100) }.toSet()
        assertThat(picked).hasSize(3)
        assertThat(picked.none { it.contains("#requiredpercent") }).isTrue()
    }

    @Test
    fun `without progress nothing is filtered`() {
        val picked = (1..200).map { formatter.pickTemplate(listOf(paceMessage, remainingMessage)) }.toSet()
        assertThat(picked).hasSize(2)
    }
}
