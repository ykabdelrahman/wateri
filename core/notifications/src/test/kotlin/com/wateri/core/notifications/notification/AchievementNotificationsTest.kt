package com.wateri.core.notifications.notification

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.notifications.testSticker
import java.util.Locale
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class AchievementNotificationsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val notifier = AndroidAchievementNotifier(
        AndroidNotificationPoster(app, NotificationChannels(app), testSticker),
        AchievementTitles { id -> "Title ${id.name}" },
    )

    @Before
    fun setUp() {
        Locale.setDefault(Locale.US)
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun posted(): Notification = shadowOf(manager).getNotification(NotificationIds.ACHIEVEMENT)

    @Test
    fun `one unlock posts on the achievements channel with its title`() {
        notifier.notifyUnlocked(setOf(AchievementId.FIRST_DRINK))

        val notification = posted()
        assertThat(notification.channelId).isEqualTo(NotificationChannels.ACHIEVEMENTS)
        assertThat(notification.extras.getString(Notification.EXTRA_TITLE)).isEqualTo("Achievement unlocked")
        assertThat(notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
            .isEqualTo("Title FIRST_DRINK")
        assertThat(manager.getNotificationChannel(NotificationChannels.ACHIEVEMENTS)).isNotNull()
    }

    @Test
    fun `several unlocks are counted in the title and listed`() {
        notifier.notifyUnlocked(setOf(AchievementId.OTHER_DRINK, AchievementId.FIRST_DRINK))

        val notification = posted()
        assertThat(notification.extras.getString(Notification.EXTRA_TITLE)).isEqualTo("2 achievements unlocked")
        val lines = notification.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)!!.map { it.toString() }
        assertThat(lines).containsExactly("Title FIRST_DRINK", "Title OTHER_DRINK").inOrder()
    }

    @Test
    fun `nothing unlocked posts nothing`() {
        notifier.notifyUnlocked(emptySet())

        assertThat(shadowOf(manager).allNotifications).isEmpty()
    }

    @Test
    fun `without the notification permission nothing is posted`() {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)

        notifier.notifyUnlocked(setOf(AchievementId.FIRST_DRINK))

        assertThat(shadowOf(manager).allNotifications).isEmpty()
    }
}
