package com.wateri.feature.widgets

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.testing.unit.GlanceAppWidgetUnitTest
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasContentDescription
import androidx.glance.testing.unit.hasText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wateri.feature.widgets.character.CharacterWidget
import com.wateri.feature.widgets.progress.ProgressWidget
import com.wateri.feature.widgets.ring.RingWidget
import com.wateri.feature.widgets.ui.WateriGlanceWidget
import com.wateri.feature.widgets.ui.WidgetSamples
import kotlin.time.Duration.Companion.seconds
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProgressWidgetsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    private fun render(widget: WateriGlanceWidget, size: DpSize, assertions: GlanceAppWidgetUnitTest.() -> Unit) =
        runGlanceAppWidgetUnitTest(timeout = 30.seconds) {
            val sample = WidgetSamples.state()
            setAppWidgetSize(size)
            setContext(context)
            provideComposable { widget.Content(sample) }
            onNode(hasContentDescription("918 ml of 2,700 ml, 34%")).assertExists()
            assertions()
        }

    @Test
    fun `ring has a readable amount and percent`() = render(RingWidget(), DpSize(140.dp, 140.dp)) {
        onNode(hasText("918 ml")).assertExists()
        onNode(hasText("34%")).assertExists()
    }

    @Test
    fun `companion includes amounts alongside the illustration`() = render(CharacterWidget(), DpSize(160.dp, 210.dp)) {
        onNode(hasText("918 ml • 34%")).assertExists()
        onNode(hasText("1,782 ml left")).assertExists()
    }

    @Test
    fun `progress bar includes a target and balance`() = render(ProgressWidget(), DpSize(250.dp, 50.dp)) {
        onNode(hasText("918 ml • 34%")).assertExists()
        onNode(hasText("1,782 ml left")).assertExists()
    }
}
