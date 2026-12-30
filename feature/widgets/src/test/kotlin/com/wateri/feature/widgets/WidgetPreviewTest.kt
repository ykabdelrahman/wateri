package com.wateri.feature.widgets

import android.content.Context
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetPreviewTest {
    @Test
    fun `fallback layouts can be inflated by a launcher with RemoteViews restrictions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val host = FrameLayout(context)
        listOf(
            R.layout.widgets_preview_cup,
            R.layout.widgets_preview_progress,
            R.layout.widgets_preview_character,
            R.layout.widgets_preview_ring,
        ).forEach { layout ->
            val preview = RemoteViews(context.packageName, layout).apply(context, host)
            assertNotNull(context.resources.getResourceName(layout), preview)
        }
    }
}
