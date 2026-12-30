package com.wateri.feature.widgets.cup

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.testing.unit.GlanceAppWidgetUnitTest
import androidx.glance.appwidget.testing.unit.hasRunCallbackClickAction
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasContentDescription
import androidx.glance.testing.unit.hasText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wateri.feature.widgets.state.WidgetState
import com.wateri.feature.widgets.ui.LogCupAction
import com.wateri.feature.widgets.ui.WidgetSamples
import kotlin.time.Duration.Companion.seconds
import org.junit.Test
import org.junit.runner.RunWith

/** The home-screen cup widget's composition (Glance unit test on Robolectric): progress text and cup buttons. */
@RunWith(AndroidJUnit4::class)
class CupWidgetContentTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val state = WidgetSamples.state()

    private fun render(size: DpSize, state: WidgetState = this.state, assertions: GlanceAssertions) =
        // The first test in a JVM pays Robolectric and Compose warm-up; Glance's 2 s default is too short for it.
        runGlanceAppWidgetUnitTest(timeout = 30.seconds) {
            setAppWidgetSize(size)
            setContext(context)
            provideComposable { CupWidget().Content(state) }
            assertions()
        }

    @Test
    fun `shows today's total, percent and what remains`() = render(CupWidget.WIDE) {
        onNode(hasText("918 ml")).assertExists()
        onNode(hasText("34%")).assertExists()
        onNode(hasText("1,782 ml left")).assertExists()
    }

    @Test
    fun `wide widget has a quick-log button per cup, each logging its own cup`() = render(CupWidget.WIDE) {
        state.cups.forEach { cup ->
            onNode(hasContentDescription("Log ${cup.name}, ${cup.volume}"))
                .assert(hasRunCallbackClickAction<LogCupAction>(actionParametersOf(LogCupAction.CupId to cup.id)))
        }
        onAllNodes(hasText("250 ml")).assertCountEquals(1)
    }

    @Test
    fun `small widget keeps only the first two cups`() = render(CupWidget.SMALL) {
        onNode(hasContentDescription("Log Water, 250 ml")).assertExists()
        onNode(hasContentDescription("Log Tea, 180 ml")).assertExists()
        onAllNodes(hasContentDescription("Log Bottle, 500 ml")).assertCountEquals(0)
        onAllNodes(hasContentDescription("Log Smoothie, 420 ml")).assertCountEquals(0)
    }

    @Test
    fun `goal reached replaces the remaining line`() =
        render(CupWidget.WIDE, state.copy(goalReached = true, percent = 104, progress = 1f)) {
            onNode(hasText("Goal reached")).assertExists()
            onNode(hasText("104%")).assertExists()
            onAllNodes(hasText("1,782 ml left")).assertCountEquals(0)
        }

    @Test
    fun `without cups it points the user to the app`() = render(CupWidget.WIDE, state.copy(cups = emptyList())) {
        onNode(hasText("Add cups in Wateri")).assertExists()
    }
}

private typealias GlanceAssertions = GlanceAppWidgetUnitTest.() -> Unit
