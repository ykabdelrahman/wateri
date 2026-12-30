package com.wateri.feature.widgets.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.SizeMode
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.wateri.feature.widgets.R
import com.wateri.feature.widgets.render.BitmapSizing
import com.wateri.feature.widgets.render.DpBox
import com.wateri.feature.widgets.render.RingRenderer
import com.wateri.feature.widgets.state.WidgetState
import com.wateri.feature.widgets.ui.WateriGlanceWidget
import com.wateri.feature.widgets.ui.WidgetCard
import com.wateri.feature.widgets.ui.WidgetColors
import com.wateri.feature.widgets.ui.isNight
import com.wateri.feature.widgets.update.WateriWidgetReceiver

/** Ring widget (2×2): the per-drink hydration ring with "34 % / 918 ml" in the centre. */
class RingWidget : WateriGlanceWidget() {
    override val sizeMode = SizeMode.Exact

    @Composable
    override fun Content(state: WidgetState) {
        val colors = WidgetColors(state.theme)
        val context = LocalContext.current
        val size = LocalSize.current
        // Keep enough space for a full, readable ring on the smallest launcher grid.
        val side = (minOf(size.width.value, size.height.value) - CARD_PADDING_DP * 2).coerceAtLeast(1f)
        val night = context.isNight()
        val bitmap = remember(state, side, night) {
            val palette = state.theme.resolve(night)
            val density = context.resources.displayMetrics.density
            val pixels = BitmapSizing.pixels(DpBox(side, side), density)
            val stroke = pixels.width * STROKE_SHARE
            RingRenderer.render(pixels, stroke, state.ringSegments, palette.track)
        }
        val description = context.getString(R.string.widgets_progress_a11y, state.total, state.goal, state.percent)
        WidgetCard(colors, padding = CARD_PADDING_DP.dp) {
            Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Image(ImageProvider(bitmap), description, GlanceModifier.fillMaxSize())
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        context.getString(R.string.widgets_percent, state.percent),
                        style = TextStyle(
                            if (state.goalReached) colors.success else colors.primary,
                            fontSize = if (side > 100) 22.sp else 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        state.total,
                        style = TextStyle(
                            colors.text,
                            fontSize = if (side > 100) 14.sp else 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }

    private companion object {
        const val CARD_PADDING_DP = 10f

        /** Stroke as a share of the ring's side (18 dp on the in-app 240 dp ring is 7.5 %; widgets read better a bit bolder). */
        const val STROKE_SHARE = 0.094f
    }
}

/** Receiver for [RingWidget]. */
class RingWidgetReceiver : WateriWidgetReceiver() {
    override val glanceAppWidget = RingWidget()
}
