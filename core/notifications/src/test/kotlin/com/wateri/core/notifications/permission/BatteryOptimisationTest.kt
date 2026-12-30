package com.wateri.core.notifications.permission

import android.app.Application
import android.os.PowerManager
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class BatteryOptimisationTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun setIgnoring(ignoring: Boolean) = shadowOf(app.getSystemService(PowerManager::class.java))
        .setIgnoringBatteryOptimizations(app.packageName, ignoring)

    private fun actions() = BatteryOptimisation.manageIntents(app).map { it.action }

    @Test
    fun `while restricted, Manage asks with the system dialog first`() {
        setIgnoring(false)

        assertThat(actions()).containsExactly(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        ).inOrder()
    }

    @Test
    fun `once exempt, Manage skips the dialog that would close without UI`() {
        setIgnoring(true)

        assertThat(actions()).containsExactly(
            Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        ).inOrder()
        assertThat(
            BatteryOptimisation.manageIntents(app).last().data.toString(),
        ).isEqualTo("package:${app.packageName}")
    }
}
