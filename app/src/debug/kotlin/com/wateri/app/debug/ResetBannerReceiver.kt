package com.wateri.app.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.wateri.feature.home.banner.BannerDismissals
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Debug builds only: clears the reminder banner's 24 h snooze so testers can re-verify it without waiting.
 * `adb shell am broadcast -a com.wateri.debug.RESET_REMINDER_BANNER -p com.wateri`
 */
class ResetBannerReceiver : BroadcastReceiver() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface DismissalsEntryPoint {
        fun bannerDismissals(): BannerDismissals
    }

    override fun onReceive(context: Context, intent: Intent) {
        EntryPointAccessors.fromApplication(context.applicationContext, DismissalsEntryPoint::class.java)
            .bannerDismissals()
            .clear()
        Log.i("WateriDebug", "Reminder banner snooze cleared")
    }
}
