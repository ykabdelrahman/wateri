package com.wateri.core.model.reminder

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ReminderSoundTest {
    @Test
    fun `every key round-trips`() {
        ReminderSound.entries.forEach { assertThat(ReminderSound.fromKey(it.key)).isEqualTo(it) }
    }

    @Test
    fun `keys are unique and stable`() {
        assertThat(ReminderSound.entries.map { it.key }).containsExactly(
            "droplet", "two_drops", "bubbles", "stream", "glass_bell", "chime", "marimba", "ping", "system", "silent",
        ).inOrder()
    }

    @Test
    fun `null, blank and unknown keys use the default droplet tone`() {
        assertThat(ReminderSound.DEFAULT).isEqualTo(ReminderSound.DROPLET)
        assertThat(ReminderSound.fromKey(null)).isEqualTo(ReminderSound.DROPLET)
        assertThat(ReminderSound.fromKey("")).isEqualTo(ReminderSound.DROPLET)
        assertThat(ReminderSound.fromKey("wm_chime")).isEqualTo(ReminderSound.DROPLET)
    }

    @Test
    fun `ids of the old picker map to the nearest tone`() {
        assertThat(ReminderSound.fromKey("sound_pour")).isEqualTo(ReminderSound.DROPLET)
        assertThat(ReminderSound.fromKey("sound_splash")).isEqualTo(ReminderSound.DROPLET)
        assertThat(ReminderSound.fromKey("sound_win")).isEqualTo(ReminderSound.CHIME)
        assertThat(ReminderSound.fromKey("sound_click")).isEqualTo(ReminderSound.PING)
        assertThat(ReminderSound.fromKey("sound_undo")).isEqualTo(ReminderSound.PING)
    }

    @Test
    fun `eight bundled tones plus phone default and silent`() {
        assertThat(ReminderSound.BUNDLED).hasSize(8)
        assertThat(ReminderSound.SYSTEM_DEFAULT.isBundled).isFalse()
        assertThat(ReminderSound.SILENT.isBundled).isFalse()
    }

    @Test
    fun `reminder settings default to the droplet tone with vibration`() {
        val settings = ReminderSettings()
        assertThat(settings.sound).isEqualTo(ReminderSound.DROPLET)
        assertThat(settings.vibrate).isTrue()
    }
}
