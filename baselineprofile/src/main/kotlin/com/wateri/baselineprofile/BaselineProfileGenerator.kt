package com.wateri.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.Until
import java.util.regex.Pattern
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Records what ART should compile at install time: a cold open of Home, one logged drink and every tab.
 * The first run walks onboarding, later ones open Home directly.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    /** Home's water never stops moving, so waiting for an idle screen would time out on every step. */
    @Before
    fun doNotWaitForIdle() {
        Configurator.getInstance().waitForIdleTimeout = 0
    }

    @Test
    fun generate() = rule.collect(packageName = "com.wateri.alarm", includeInStartupProfile = true) {
        killProcess()
        pressHome()
        startActivityAndWait()
        if (device.wait(Until.hasObject(By.text("Welcome to Wateri")), 3_000)) {
            finishOnboarding()
            killProcess()
            startActivityAndWait()
        }
        tap(Pattern.compile("Log 250 ml of Water.*"), byDescription = true)
        // The first drink and a reached goal open a celebration sheet over the tabs.
        if (!device.wait(Until.hasObject(By.text("History")), SHEET_CHECK_MS)) device.pressBack()
        listOf("History", "Badges", "Settings").forEach { tab ->
            tap(Pattern.compile(tab))
            check(device.wait(Until.hasObject(By.text(tab)), TIMEOUT))
            device.swipe(
                device.displayWidth / 2,
                device.displayHeight * 2 / 3,
                device.displayWidth / 2,
                device.displayHeight / 3,
                SWIPE_STEPS,
            )
        }
        tap(Pattern.compile("Today"))
        tap(Pattern.compile("Log a drink"))
        Thread.sleep(SETTLE_MS)
    }

    private fun MacrobenchmarkScope.finishOnboarding() {
        val steps = listOf("Male", "Sedentary", "Not now", "Start hydrating")
        // Answer a question when it is on screen, otherwise continue, until Home appears.
        repeat(MAX_STEPS) {
            if (device.hasObject(By.text("Quick add"))) return
            val answer = steps.firstNotNullOfOrNull { device.findObject(By.text(it).selected(false)) }
            (answer ?: device.findObject(By.text("Continue")))?.click()
            Thread.sleep(SETTLE_MS)
            if (answer != null) device.findObject(By.text("Continue"))?.click()
            Thread.sleep(SETTLE_MS)
        }
        error("Onboarding never reached Home")
    }

    private fun MacrobenchmarkScope.tap(label: Pattern, byDescription: Boolean = false) {
        val selector = if (byDescription) By.desc(label) else By.text(label)
        checkNotNull(device.wait(Until.findObject(selector), TIMEOUT)) { "No $label on screen" }.click()
        Thread.sleep(SETTLE_MS)
    }

    private companion object {
        const val TIMEOUT = 10_000L
        const val SETTLE_MS = 700L
        const val SHEET_CHECK_MS = 1_500L
        const val SWIPE_STEPS = 20
        const val MAX_STEPS = 40
    }
}
