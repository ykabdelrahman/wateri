package com.wateri.core.notifications

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.reminder.PlannedReminder
import com.wateri.core.domain.reminder.ReminderGate.Reason
import com.wateri.core.domain.reminder.ReminderMessageFormatter
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.notifications.notification.AchievementContent
import com.wateri.core.notifications.notification.NotificationPoster
import com.wateri.core.notifications.notification.QuickLogAction
import com.wateri.core.notifications.notification.ReminderContent
import com.wateri.core.notifications.notification.ReminderFireHandler
import com.wateri.core.notifications.notification.ReminderStrings
import com.wateri.core.notifications.notification.SummaryContent
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ReminderFireHandlerTest {
    private class RecordingPoster : NotificationPoster {
        val reminders = mutableListOf<ReminderContent>()
        val summaries = mutableListOf<SummaryContent>()

        override fun showReminder(content: ReminderContent) {
            reminders += content
        }

        override fun showSummary(content: SummaryContent) {
            summaries += content
        }

        override fun showAchievements(content: AchievementContent) = Unit

        override fun cancel(notificationId: Int) = Unit
    }

    private var settings = ReminderSettings(
        snoozeAfterLogMinutes = 30,
        messages = listOf(ReminderMessage(1, "#name, #currentpercentage of #dailygoal")),
    )
    private var appSettings = AppSettings()
    private var consumed = 500.0
    private var slots = emptyList<Reminder>()
    private var lastLog: Instant? = null
    private val today = LocalDate.of(2026, 10, 21)
    private val poster = RecordingPoster()
    private val diagnostics = RecordingDiagnostics()
    private val clock = FakeClock(at("2026-10-21T10:05"))

    private val handler = ReminderFireHandler(
        reminders = mockk<ReminderRepository> {
            coEvery { getSettings() } answers { settings }
            coEvery { getStaticReminders() } answers { slots }
        },
        profiles = mockk<ProfileRepository> { coEvery { get() } returns profile(goal = 2_000.0) },
        logs = mockk<DrinkLogRepository> {
            coEvery { totalHydratedForDay(today) } answers { Milliliters(consumed) }
            coEvery { lastLoggedAt() } answers { lastLog }
        },
        cups = mockk<CupRepository> {
            every { observeActive() } returns flowOf(
                listOf(cup(1, 250.0), cup(2, 350.0, "Tea"), cup(3, 500.0, "Bottle"), cup(4, 750.0)),
            )
        },
        settings = mockk<SettingsRepository> { coEvery { get() } answers { appSettings } },
        poster = poster,
        strings = object : ReminderStrings {
            override val reminderTitle = "Time to hydrate"

            override val defaultName = "Hey"

            override fun template(template: String) = template

            override fun cupName(name: String) = name

            override fun quickLogLabel(volume: String, cupName: String) = "$volume $cupName"
        },
        clock = clock,
        formatter = ReminderMessageFormatter(),
        diagnostics = diagnostics,
    )

    @Before
    fun englishLocale() {
        Locale.setDefault(Locale.US)
    }

    private fun planned(at: String = "2026-10-21T10:00", checkpoint: Int? = null) =
        PlannedReminder(id = 5, at = at(at), checkpointPercent = checkpoint, day = today)

    @Test
    fun `posts the formatted reminder with the first three cups`() = runTest {
        val decision = handler.onReminder(planned())
        assertThat(decision.fire).isTrue()
        val content = poster.reminders.single()
        assertThat(content.title).isEqualTo("Time to hydrate")
        assertThat(content.text).isEqualTo("Sam, 25% of 2000 ml")
        assertThat(content.actions.map(QuickLogAction::cupId)).containsExactly(1L, 2L, 3L).inOrder()
        assertThat(content.actions.map(QuickLogAction::label)).containsExactly("250 ml", "350 ml", "500 ml").inOrder()
        assertThat(content.actions.first().description).isEqualTo("250 ml Water")
        assertThat(content.sticker).isEqualTo(profile().characterId)
    }

    @Test
    fun `reminders respect the sticker preference`() = runTest {
        appSettings = appSettings.copy(notificationStickers = false)
        handler.onReminder(planned())
        assertThat(poster.reminders.single().sticker).isNull()
    }

    @Test
    fun `past the goal a pace message is replaced by the neutral text`() = runTest {
        settings =
            settings.copy(messages = listOf(ReminderMessage(4, "You should be at #requiredpercent of your goal")))
        consumed = 4_760.0
        handler.onReminder(planned())
        assertThat(poster.reminders.single().text).isEqualTo(ReminderMessageFormatter.FALLBACK_TEXT)
    }

    @Test
    fun `gate blocks a late alarm and posts nothing`() = runTest {
        clock.now = at("2026-10-21T11:30")
        assertThat(handler.onReminder(planned()).reason).isEqualTo(Reason.TOO_LATE)
        assertThat(poster.reminders).isEmpty()
    }

    @Test
    fun `an inexactly armed alarm may be later before it is dropped`() = runTest {
        clock.now = at("2026-10-21T11:30")
        assertThat(handler.onReminder(planned(), armedInexact = true).fire).isTrue()
        clock.now = at("2026-10-21T12:00")
        assertThat(handler.onReminder(planned(), armedInexact = true).reason).isEqualTo(Reason.TOO_LATE)
    }

    @Test
    fun `fixed-time required percent runs from the first to the last enabled slot`() = runTest {
        settings = settings.copy(messages = listOf(ReminderMessage(4, "#requiredpercent")))
        consumed = 0.0
        // 06:00..14:00 makes 10:05 51 %; the hidden 08:00..19:00 window would say 19 %.
        slots = listOf(slot(1, "06:00"), slot(2, "14:00"), slot(3, "22:00", enabled = false))
        handler.onReminder(planned())
        assertThat(poster.reminders.single().text).isEqualTo("51%")
    }

    @Test
    fun `recent log snoozes the reminder`() = runTest {
        lastLog = at("2026-10-21T09:50")
        assertThat(handler.onReminder(planned()).reason).isEqualTo(Reason.SNOOZED_AFTER_LOG)
        assertThat(poster.reminders).isEmpty()
    }

    @Test
    fun `water level checkpoint uses today's progress`() = runTest {
        assertThat(handler.onReminder(planned(checkpoint = 15)).reason).isEqualTo(Reason.CHECKPOINT_REACHED)
        assertThat(handler.onReminder(planned(checkpoint = 30)).fire).isTrue()
    }

    @Test
    fun `summary reports percent and volumes`() = runTest {
        consumed = 1_700.0
        handler.onSummary(today)
        assertThat(poster.summaries.single()).isEqualTo(SummaryContent(85, "1,700 ml", "2,000 ml"))
    }

    @Test
    fun `summary defaults to the current app day and respects the toggle`() = runTest {
        handler.onSummary()
        assertThat(poster.summaries).hasSize(1)
        settings = settings.copy(summaryEnabled = false)
        handler.onSummary(today)
        assertThat(poster.summaries).hasSize(1)
    }

    @Test
    fun `diagnostics keep the gate reason and lateness but never amounts, names or message text`() = runTest {
        consumed = 1_337.0
        handler.onReminder(planned())
        handler.onSummary(today)

        val log = diagnostics.text
        assertThat(log).contains("reminder 5 planned 2026-10-21T10:00")
        assertThat(log).contains("late 300s gate=FIRE")
        val reminder = poster.reminders.single()
        val summary = poster.summaries.single()
        val personal = listOf("1337", "1,337", "2000", "2,000", "Sam", reminder.text, summary.consumed, "67") +
            reminder.actions.map(QuickLogAction::label)
        personal.forEach { assertThat(log).doesNotContain(it) }
    }

    private fun slot(id: Long, time: String, enabled: Boolean = true) =
        Reminder(id, LocalTime.parse(time), enabled, isDefault = true)
}
