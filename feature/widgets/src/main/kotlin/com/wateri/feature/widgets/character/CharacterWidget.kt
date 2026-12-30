package com.wateri.feature.widgets.character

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
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.wateri.feature.widgets.R
import com.wateri.feature.widgets.render.BitmapSizing
import com.wateri.feature.widgets.render.CharacterRenderer
import com.wateri.feature.widgets.render.DpBox
import com.wateri.feature.widgets.state.WidgetState
import com.wateri.feature.widgets.ui.WateriGlanceWidget
import com.wateri.feature.widgets.ui.WidgetCard
import com.wateri.feature.widgets.ui.WidgetColors
import com.wateri.feature.widgets.ui.isNight
import com.wateri.feature.widgets.update.WateriWidgetReceiver

/** Companion widget (2×3): the selected companion filled to today's level, total and remaining below. */
class CharacterWidget : WateriGlanceWidget() {
    override val sizeMode = SizeMode.Exact

    @Composable
    override fun Content(state: WidgetState) {
        val colors = WidgetColors(state.theme)
        val context = LocalContext.current
        val size = LocalSize.current
        val box = DpBox(size.width.value, (size.height.value - LABELS_DP).coerceAtLeast(1f))
        val night = colors.dark(context.isNight())
        val bitmap = remember(state, box, night) {
            val density = context.resources.displayMetrics.density
            CharacterRenderer.render(
                size = BitmapSizing.pixels(box, density),
                character = state.character,
                progress = state.progress,
                bands = state.bands,
                night = night,
            )
        }
        val description = context.getString(R.string.widgets_progress_a11y, state.total, state.goal, state.percent)
        WidgetCard(colors, padding = 0.dp) {
            Column(GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(GlanceModifier.fillMaxWidth().defaultWeight(), contentAlignment = Alignment.Center) {
                    Image(
                        ImageProvider(bitmap),
                        description,
                        GlanceModifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
                Column(
                    GlanceModifier.height(LABELS_DP.dp).fillMaxWidth().padding(horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        context.getString(R.string.widgets_total_percent, state.total, state.percent),
                        style = TextStyle(
                            colors.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        if (state.goalReached) {
                            context.getString(R.string.widgets_goal_reached)
                        } else {
                            context.getString(R.string.widgets_remaining, state.remaining)
                        },
                        style = TextStyle(colors.textMuted, fontSize = 12.sp, textAlign = TextAlign.Center),
                        maxLines = 1,
                    )
                }
            }
        }
    }

    private companion object {
        /** Height reserved for the two label lines under the character. */
        const val LABELS_DP = 54f
    }
}

/** Receiver for [CharacterWidget]. */
class CharacterWidgetReceiver : WateriWidgetReceiver() {
    override val glanceAppWidget = CharacterWidget()
}
