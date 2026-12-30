package com.wateri.core.data.backup

import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.SAMPLE_LOG
import com.wateri.core.data.SAMPLE_PROFILE
import com.wateri.core.domain.backup.BackupFormatException
import com.wateri.core.domain.backup.BackupSnapshot
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderSound
import java.time.Instant
import java.time.LocalTime
import org.junit.Assert.assertThrows
import org.junit.Test

class JsonBackupCodecTest {
    private val codec = JsonBackupCodec()
    private val snapshot = BackupSnapshot(
        exportedAt = Instant.parse("2026-10-21T10:00:00Z"),
        profile = SAMPLE_PROFILE,
        appSettings = AppSettings(onboardingCompleted = true, firstUseAt = Instant.parse("2025-01-02T03:04:05Z")),
        reminderSettings = ReminderSettings(
            intervalMinutes = 30,
            alarmClockMode = AlarmClockMode.NEVER,
            sound = ReminderSound.GLASS_BELL,
            vibrate = false,
            summaryTime = LocalTime.of(21, 30),
        ),
        staticReminders = listOf(Reminder(1, LocalTime.of(8, 0), isEnabled = true, isDefault = true)),
        cups = DefaultCups.all,
        drinkTypes = DrinkCatalog.all,
        logs = listOf(SAMPLE_LOG, SAMPLE_LOG.copy(id = 8, notes = null, isArchived = false)),
        achievements = listOf(Achievement(AchievementId.FIRST_DRINK, Instant.parse("2026-10-20T08:00:00Z"), 1f)),
    )

    @Test
    fun `encode then decode returns the same snapshot`() {
        assertThat(codec.decode(codec.encode(snapshot))).isEqualTo(snapshot)
    }

    @Test
    fun `output is versioned and marked`() {
        val text = codec.encode(snapshot)
        assertThat(text).contains("\"app\":\"wateri\"")
        assertThat(text).contains("\"version\":4")
    }

    @Test
    fun `rejects garbage foreign files and future versions`() {
        assertThrows(BackupFormatException::class.java) { codec.decode("not json") }
        assertThrows(BackupFormatException::class.java) { codec.decode("{}") }
        val foreign = codec.encode(snapshot).replace("\"app\":\"wateri\"", "\"app\":\"other\"")
        assertThrows(BackupFormatException::class.java) { codec.decode(foreign) }
        val future = codec.encode(snapshot).replace("\"version\":4", "\"version\":99")
        assertThrows(BackupFormatException::class.java) { codec.decode(future) }
    }

    @Test
    fun `invalid values inside a well formed file are reported`() {
        val broken = codec.encode(snapshot).replace("\"hydrationFactor\":0.9", "\"hydrationFactor\":9.0")
        assertThrows(BackupFormatException::class.java) { codec.decode(broken) }
    }

    @Test
    fun `unknown achievements are skipped`() {
        val text = codec.encode(snapshot).replace("\"FIRST_DRINK\"", "\"RETIRED\"")
        assertThat(codec.decode(text).achievements).isEmpty()
    }

    @Test
    fun `version 1 files without goals or first use still decode`() {
        val v1 = codec.encode(snapshot)
            .replace("\"version\":4", "\"version\":1")
            .replace(Regex(",\"goalAtLogMl\":[^,}]+"), "")
            .replace(Regex(",\"firstUseAt\":\"[^\"]+\""), "")
        val decoded = codec.decode(v1)
        assertThat(decoded.version).isEqualTo(1)
        assertThat(decoded.logs.all { it.goalAtLog == null }).isTrue()
        assertThat(decoded.appSettings.firstUseAt).isNull()
    }

    @Test
    fun `version 2 files without an alarm clock mode restore it as AUTO`() {
        val v2 = codec.encode(snapshot)
            .replace("\"version\":4", "\"version\":2")
            .replace(",\"alarmClockMode\":\"NEVER\"", "")
        val decoded = codec.decode(v2)
        assertThat(decoded.version).isEqualTo(2)
        assertThat(decoded.reminderSettings.alarmClockMode).isEqualTo(AlarmClockMode.AUTO)
    }

    @Test
    fun `version 3 files with an old or missing sound id and no vibrate flag restore`() {
        val v3 = codec.encode(snapshot)
            .replace("\"version\":4", "\"version\":3")
            .replace("\"soundId\":\"glass_bell\"", "\"soundId\":\"sound_win\"")
            .replace(",\"vibrate\":false", "")
            .replace(",\"summaryTime\":\"21:30\"", "")
        val decoded = codec.decode(v3)
        assertThat(decoded.version).isEqualTo(3)
        assertThat(decoded.reminderSettings.sound).isEqualTo(ReminderSound.CHIME)
        assertThat(decoded.reminderSettings.vibrate).isTrue()
        assertThat(decoded.reminderSettings.summaryTime).isNull()
        val nullSound = codec.decode(v3.replace("\"soundId\":\"sound_win\"", "\"soundId\":null"))
        assertThat(nullSound.reminderSettings.sound).isEqualTo(ReminderSound.DROPLET)
    }

    @Test
    fun `an archived custom drink round-trips and older files read as not archived`() {
        val custom = DrinkType(70, "Kale juice", "glass", "#00AA00", HydrationFactor(0.9), 0.0, false, 60, true, true)
        val withCustom = snapshot.copy(drinkTypes = snapshot.drinkTypes + custom)
        val text = codec.encode(withCustom)
        assertThat(codec.decode(text).drinkTypes.last()).isEqualTo(custom)

        // Only drink types carry isArchived right after isCustom; older files had no such field there.
        val old = text.replace(Regex("(\"isCustom\":(true|false)),\"isArchived\":(true|false)"), "$1")
        assertThat(old).doesNotContain("\"isCustom\":true,\"isArchived\"")
        assertThat(codec.decode(old).drinkTypes.last().isArchived).isFalse()
    }
}
