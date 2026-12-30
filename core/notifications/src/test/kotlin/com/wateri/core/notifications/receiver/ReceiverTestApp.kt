package com.wateri.core.notifications.receiver

import android.app.Application
import android.content.BroadcastReceiver
import android.os.Looper
import dagger.hilt.internal.GeneratedComponentManager
import org.robolectric.Shadows.shadowOf

/**
 * Stands in for the `@HiltAndroidApp` application: Hilt's generated receiver base classes ask the application for
 * its component and call `inject…(receiver)` on it, so this "component" hands each receiver to [inject], where a
 * test sets the `@Inject` fields to fakes. No Hilt test runner or test components needed.
 */
class ReceiverTestApp :
    Application(),
    GeneratedComponentManager<Any> {
    var inject: (BroadcastReceiver) -> Unit = { error("No injection set up for $it") }

    private val component = object :
        ReminderAlarmReceiver_GeneratedInjector,
        QuickLogReceiver_GeneratedInjector,
        BootReceiver_GeneratedInjector,
        TimeChangeReceiver_GeneratedInjector,
        DayResetReceiver_GeneratedInjector {
        override fun injectReminderAlarmReceiver(reminderAlarmReceiver: ReminderAlarmReceiver) =
            inject(reminderAlarmReceiver)

        override fun injectQuickLogReceiver(quickLogReceiver: QuickLogReceiver) = inject(quickLogReceiver)

        override fun injectBootReceiver(bootReceiver: BootReceiver) = inject(bootReceiver)

        override fun injectTimeChangeReceiver(timeChangeReceiver: TimeChangeReceiver) = inject(timeChangeReceiver)

        override fun injectDayResetReceiver(dayResetReceiver: DayResetReceiver) = inject(dayResetReceiver)
    }

    override fun generatedComponent(): Any = component
}

/**
 * Receivers finish their work on `Dispatchers.IO` after `goAsync()`: keep delivering main-looper work (the
 * broadcast itself, follow-up broadcasts) until [condition] holds.
 */
fun awaitUntil(timeoutMs: Long = 5_000, condition: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (!condition()) {
        check(System.currentTimeMillis() < deadline) { "Condition not met within $timeoutMs ms" }
        shadowOf(Looper.getMainLooper()).idle()
        Thread.sleep(10)
    }
}

/** Delivers what is queued now, then gives a (wrongly) launched coroutine time to show up. */
fun settle() {
    shadowOf(Looper.getMainLooper()).idle()
    Thread.sleep(200)
    shadowOf(Looper.getMainLooper()).idle()
}
