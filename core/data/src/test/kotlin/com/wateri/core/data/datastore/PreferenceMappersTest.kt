package com.wateri.core.data.datastore

import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.SAMPLE_PROFILE
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.model.reminder.ReminderType
import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.serialization.KSerializer
import org.junit.Test

class PreferenceMappersTest {
    private fun <T> json(dto: T, serializer: KSerializer<T>) = WateriJson.encodeToString(serializer, dto)

    @Test
    fun `profile survives a JSON round trip`() {
        val text = json(SAMPLE_PROFILE.toDto(), ProfileDto.serializer())
        assertThat(WateriJson.decodeFromString(ProfileDto.serializer(), text).toModel()).isEqualTo(SAMPLE_PROFILE)
    }

    @Test
    fun `app settings survive a JSON round trip`() {
        val settings = AppSettings(
            darkMode = DarkMode.DARK,
            homeLayout = HomeLayout.RING,
            weekStart = DayOfWeek.MONDAY,
            onboardingCompleted = true,
            firstUseAt = java.time.Instant.parse("2026-10-21T09:00:00Z"),
        )
        val text = json(settings.toDto(), AppSettingsDto.serializer())
        assertThat(WateriJson.decodeFromString(AppSettingsDto.serializer(), text).toModel()).isEqualTo(settings)
        assertThat(AppSettingsDto().toModel()).isEqualTo(AppSettings())
    }

    @Test
    fun `reminder settings survive a JSON round trip`() {
        val settings = ReminderSettings(
            type = ReminderType.WATER_LEVEL,
            start = LocalTime.of(7, 15),
            end = LocalTime.of(23, 45),
            intervalMinutes = 90,
            weekDays = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
            stopAtGoal = true,
            snoozeAfterLogMinutes = null,
            messages = listOf(ReminderMessage(9, "Drink, #name!", isActive = false, isCustom = true)),
            sound = ReminderSound.MARIMBA,
            vibrate = false,
            alarmClockMode = AlarmClockMode.ALWAYS,
            summaryTime = LocalTime.of(21, 30),
        )
        val text = json(settings.toDto(), ReminderSettingsDto.serializer())
        assertThat(WateriJson.decodeFromString(ReminderSettingsDto.serializer(), text).toModel()).isEqualTo(settings)
        assertThat(ReminderSettingsDto().toModel()).isEqualTo(ReminderSettings())
    }

    @Test
    fun `stored sound ids from older versions map onto the sound catalogue`() {
        assertThat(ReminderSettingsDto(soundId = null).toModel().sound).isEqualTo(ReminderSound.DROPLET)
        assertThat(ReminderSettingsDto(soundId = "sound_pour").toModel().sound).isEqualTo(ReminderSound.DROPLET)
        assertThat(ReminderSettingsDto(soundId = "sound_win").toModel().sound).isEqualTo(ReminderSound.CHIME)
        assertThat(ReminderSettingsDto(soundId = "wm_chime").toModel().sound).isEqualTo(ReminderSound.DROPLET)
        assertThat(ReminderSettingsDto(soundId = "silent").toModel().sound).isEqualTo(ReminderSound.SILENT)
        assertThat(ReminderSettings(sound = ReminderSound.SYSTEM_DEFAULT).toDto().soundId).isEqualTo("system")
    }

    @Test
    fun `JSON without the vibrate field keeps vibration on`() {
        val text = """{"isEnabled":true,"soundId":"sound_click"}"""
        val model = WateriJson.decodeFromString(ReminderSettingsDto.serializer(), text).toModel()
        assertThat(model.vibrate).isTrue()
        assertThat(model.sound).isEqualTo(ReminderSound.PING)
    }

    @Test
    fun `JSON without a summary time keeps the summary at the window end`() {
        val text = """{"isEnabled":true,"end":"20:15"}"""
        val model = WateriJson.decodeFromString(ReminderSettingsDto.serializer(), text).toModel()
        assertThat(model.summaryTime).isNull()
        assertThat(model.summaryAt).isEqualTo(LocalTime.of(20, 15))
        assertThat(ReminderSettingsDto(summaryTime = "nonsense").toModel().summaryTime).isNull()
    }

    @Test
    fun `stored app settings with the retired water level indicator still decode`() {
        val text = """{"homeLayout":"GRID","waterLevelIndicator":true}"""
        val model = WateriJson.decodeFromString(AppSettingsDto.serializer(), text).toModel()
        assertThat(model.homeLayout).isEqualTo(HomeLayout.GRID)
    }

    @Test
    fun `an unset week start takes the locale's first day, a stored one wins`() {
        assertThat(AppSettingsDto().toModel(DayOfWeek.SATURDAY).weekStart).isEqualTo(DayOfWeek.SATURDAY)
        assertThat(AppSettingsDto(weekStart = "SUNDAY").toModel(DayOfWeek.SATURDAY).weekStart)
            .isEqualTo(DayOfWeek.SUNDAY)
    }

    @Test
    fun `bad stored values fall back to defaults instead of crashing`() {
        val dto = ReminderSettingsDto(
            type = "LUNAR",
            start = "25:99",
            intervalMinutes = 7,
            snoozeAfterLogMinutes = -5,
            weekDays = listOf("FUNDAY"),
            alarmClockMode = "SOMETIMES",
        )
        val model = dto.toModel()
        assertThat(model.type).isEqualTo(ReminderType.STATIC)
        assertThat(model.start).isEqualTo(LocalTime.of(8, 0))
        assertThat(model.intervalMinutes).isEqualTo(60)
        assertThat(model.snoozeAfterLogMinutes).isNull()
        assertThat(model.alarmClockMode).isEqualTo(AlarmClockMode.AUTO)
        assertThat(model.weekDays).isEmpty()
        val profile = ProfileDto(gender = "?", characterId = "", dayStartAt = "x").toModel()
        assertThat(profile.dayStartAt).isEqualTo(LocalTime.MIDNIGHT)
    }

    @Test
    fun `unknown keys in stored JSON are ignored`() {
        val text = """{"name":"Ann","futureField":42,"goalMl":2000.0}"""
        assertThat(WateriJson.decodeFromString(ProfileDto.serializer(), text).toModel().name).isEqualTo("Ann")
    }
}
