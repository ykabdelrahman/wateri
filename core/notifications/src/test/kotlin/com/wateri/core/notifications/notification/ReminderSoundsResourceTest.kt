package com.wateri.core.notifications.notification

import android.annotation.SuppressLint
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.reminder.ReminderSound
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderSoundsResourceTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @SuppressLint("DiscouragedApi") // The channel addresses the file by name, so that is what must resolve.
    @Test
    fun `every bundled tone resolves by name to its raw file`() {
        ReminderSound.BUNDLED.forEach { sound ->
            val byName = app.resources.getIdentifier(sound.rawName, "raw", app.packageName)
            assertThat(byName).isNotEqualTo(0)
            assertThat(byName).isEqualTo(sound.rawRes)
            app.resources.openRawResource(byName).use { assertThat(it.read()).isNotEqualTo(-1) }
        }
    }

    @Test
    fun `phone default and silent have no bundled file`() {
        listOf(ReminderSound.SYSTEM_DEFAULT, ReminderSound.SILENT).forEach {
            assertThat(it.rawRes).isNull()
            assertThat(it.rawName).isNull()
        }
        assertThat(ReminderSound.SILENT.uri(app)).isNull()
    }
}
