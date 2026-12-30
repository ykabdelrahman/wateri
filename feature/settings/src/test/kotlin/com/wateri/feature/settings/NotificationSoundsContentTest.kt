package com.wateri.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.notifications.notification.PreviewResult
import com.wateri.core.notifications.notification.SoundPreviewer
import com.wateri.feature.settings.reminders.NotificationSoundsContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationSoundsContentTest {
    @get:Rule
    val compose = createComposeRule()

    private val previewer = FakePreviewer()
    private var vibrate = true

    private fun showScreen(initial: ReminderSound = ReminderSound.DROPLET) = compose.setContent {
        WateriTheme {
            var sound by remember { mutableStateOf(initial) }
            NotificationSoundsContent(sound, vibrate, { sound = it }, { vibrate = it }, {}, previewer)
        }
    }

    private fun row(text: String) = compose.onNode(hasText(text) and isSelectable())

    @Test
    fun `lists the eight tones plus phone default and silent, with the stored one selected`() {
        showScreen()

        row("Droplet").assertIsSelected()
        listOf("Two drops", "Bubbles", "Stream", "Glass bell", "Chime", "Marimba", "Ping", "Phone default", "Silent")
            .forEach { row(it).performScrollTo().assertIsNotSelected() }
    }

    @Test
    fun `tapping a tone previews and selects it`() {
        showScreen()

        row("Marimba").performScrollTo().performClick()

        row("Marimba").assertIsSelected()
        row("Droplet").assertIsNotSelected()
        assertThat(previewer.previewed).containsExactly(ReminderSound.MARIMBA)
    }

    @Test
    fun `a muted phone shows the note`() {
        previewer.muted = true
        showScreen()

        compose.onNodeWithText("Your phone is on silent", substring = true).assertExists()
    }

    @Test
    fun `no muted note on a phone with sound`() {
        showScreen()

        compose.onNodeWithText("Your phone is on silent", substring = true).assertDoesNotExist()
    }

    @Test
    fun `vibrate is a switch`() {
        showScreen()

        val toggle = compose.onNode(hasText("Vibrate") and isToggleable()).performScrollTo()
        toggle.assertIsOn().performClick()

        assertThat(vibrate).isFalse()
    }

    @Test
    fun `the summary note is shown and the preview stops when the screen leaves`() {
        val visible = mutableStateOf(true)
        compose.setContent {
            WateriTheme {
                if (visible.value) {
                    NotificationSoundsContent(ReminderSound.PING, vibrate, {}, {}, {}, previewer)
                }
            }
        }
        compose.onNodeWithText("The daily summary uses", substring = true).performScrollTo().assertExists()

        visible.value = false
        compose.waitForIdle()

        assertThat(previewer.stops).isAtLeast(1)
    }

    private class FakePreviewer : SoundPreviewer {
        val previewed = mutableListOf<ReminderSound>()
        var muted = false
        var stops = 0

        override fun preview(sound: ReminderSound): PreviewResult {
            previewed += sound
            return if (muted) PreviewResult.MUTED else PreviewResult.PLAYING
        }

        override fun isMuted() = muted

        override fun stop() {
            stops++
        }
    }
}
