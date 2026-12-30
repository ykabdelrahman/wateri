package com.wateri.core.notifications.receiver

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.notifications.alarm.ReminderIntents
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Boot, update, exact-alarm permission, clock and day-reset broadcasts all end in one `rescheduleAll()`. */
@RunWith(AndroidJUnit4::class)
@Config(application = ReceiverTestApp::class)
class RescheduleReceiversTest {
    private val app = ApplicationProvider.getApplicationContext<ReceiverTestApp>()
    private val scheduler = CountingScheduler()

    @Before
    fun setUp() {
        app.inject = { receiver ->
            when (receiver) {
                is BootReceiver -> {
                    receiver.scheduler = scheduler
                    receiver.diagnostics = DiagnosticsLog.NONE
                }

                is TimeChangeReceiver -> {
                    receiver.scheduler = scheduler
                    receiver.diagnostics = DiagnosticsLog.NONE
                }

                is DayResetReceiver -> {
                    receiver.scheduler = scheduler
                    receiver.diagnostics = DiagnosticsLog.NONE
                }

                else -> error("unexpected $receiver")
            }
        }
    }

    private fun assertReschedules(intent: Intent) {
        app.sendBroadcast(intent)
        awaitUntil { scheduler.rescheduled.get() >= 1 }
        settle()
        assertThat(scheduler.rescheduled.get()).isEqualTo(1)
    }

    @Test
    fun `boot completed re-arms through the manifest filter`() = assertReschedules(Intent(Intent.ACTION_BOOT_COMPLETED))

    @Test
    fun `app update re-arms`() = assertReschedules(Intent(Intent.ACTION_MY_PACKAGE_REPLACED))

    @Test
    fun `exact-alarm permission change re-arms`() =
        assertReschedules(Intent("android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"))

    @Test
    fun `clock change re-plans`() = assertReschedules(Intent(Intent.ACTION_TIME_CHANGED))

    @Test
    fun `time zone change re-plans`() = assertReschedules(Intent(Intent.ACTION_TIMEZONE_CHANGED))

    @Test
    fun `date change re-plans`() = assertReschedules(Intent(Intent.ACTION_DATE_CHANGED))

    @Test
    fun `the day reset alarm's PendingIntent re-plans`() {
        ReminderIntents.dayReset(app)!!.send()
        awaitUntil { scheduler.rescheduled.get() == 1 }
    }

    @Test
    fun `other actions sent straight to the receivers are ignored`() {
        app.sendBroadcast(Intent(app, BootReceiver::class.java).setAction(Intent.ACTION_SCREEN_ON))
        app.sendBroadcast(Intent(app, TimeChangeReceiver::class.java).setAction(Intent.ACTION_SCREEN_OFF))
        app.sendBroadcast(Intent(app, DayResetReceiver::class.java).setAction(ReminderIntents.ACTION_SUMMARY))
        settle()

        assertThat(scheduler.rescheduled.get()).isEqualTo(0)
    }
}
