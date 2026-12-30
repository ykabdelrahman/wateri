package com.wateri.core.notifications.notification

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.reminder.ReminderSound
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationSoundPreviewerTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val players = mutableListOf<FakePlayer>()
    private var muted = false
    private val previewer =
        NotificationSoundPreviewer(app, muted = { muted }, newPlayer = { FakePlayer().also(players::add) })

    @Test
    fun `plays the channel's uri`() {
        assertThat(previewer.preview(ReminderSound.PING)).isEqualTo(PreviewResult.PLAYING)

        assertThat(players.single().played.toString()).isEqualTo("android.resource://${app.packageName}/raw/notif_ping")
    }

    @Test
    fun `a second preview releases the first`() {
        previewer.preview(ReminderSound.PING)
        previewer.preview(ReminderSound.CHIME)

        assertThat(players.map { it.released }).containsExactly(true, false).inOrder()
    }

    @Test
    fun `silent plays nothing and stops the current preview`() {
        previewer.preview(ReminderSound.PING)

        assertThat(previewer.preview(ReminderSound.SILENT)).isEqualTo(PreviewResult.SILENT)
        assertThat(players).hasSize(1)
        assertThat(players.single().released).isTrue()
    }

    @Test
    fun `a muted ringer is reported`() {
        muted = true

        assertThat(previewer.preview(ReminderSound.DROPLET)).isEqualTo(PreviewResult.MUTED)
        assertThat(previewer.isMuted()).isTrue()
    }

    @Test
    fun `stop releases the player`() {
        previewer.preview(ReminderSound.SYSTEM_DEFAULT)
        previewer.stop()

        assertThat(players.single().released).isTrue()
    }

    private class FakePlayer : PreviewPlayer {
        var played: Uri? = null
        var released = false

        override fun play(uri: Uri) {
            played = uri
        }

        override fun release() {
            released = true
        }
    }
}
