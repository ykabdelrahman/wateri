package com.wateri.core.notifications.permission

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings
import androidx.core.net.toUri

/**
 * Battery-optimisation exemption. Exemption keeps Doze from deferring reminders and, on some ROMs (e.g. XOS
 * "Hiber"), from freezing the app and holding its alarms until it is opened again. OEM auto-start pages were tried
 * and dropped: on XOS they did not stop Hiber (phone reports S13, D5).
 */
object BatteryOptimisation {
    fun isIgnoring(context: Context): Boolean =
        context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)

    /**
     * The system "Allow app to run in background?" dialog. Reminders are the app's core function and the user taps a
     * button to get here, which is the use the platform allows this for.
     */
    @SuppressLint("BatteryLife")
    fun requestIgnoreIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, "package:${context.packageName}".toUri())

    /** The full battery-optimisation list, if the request dialog is unavailable. */
    fun settingsListIntent(): Intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)

    /** This app's system details page: the last resort, battery settings are one tap away from it. */
    fun appDetailsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())

    /**
     * The ways to reach the exemption, best first; open the first one that resolves. When the app is already exempt
     * the request dialog is skipped: the platform activity finishes at once without UI (and without throwing), so it
     * would swallow the tap instead of falling back to the list where the user can restrict the app again.
     */
    fun manageIntents(context: Context, ignoring: Boolean = isIgnoring(context)): List<Intent> = if (ignoring) {
        listOf(settingsListIntent(), appDetailsIntent(context))
    } else {
        listOf(requestIgnoreIntent(context), settingsListIntent(), appDetailsIntent(context))
    }
}
