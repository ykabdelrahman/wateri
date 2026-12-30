package com.wateri.feature.widgets.progress

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.wateri.feature.widgets.R
import com.wateri.feature.widgets.state.WidgetState
import com.wateri.feature.widgets.ui.WateriGlanceWidget
import com.wateri.feature.widgets.ui.WidgetCard
import com.wateri.feature.widgets.ui.WidgetColors
import com.wateri.feature.widgets.update.WateriWidgetReceiver

/** Horizontal progress widget (4×1): "918 ml • 34 %", remaining, and a thin bar — the home bottom line. */
class ProgressWidget : WateriGlanceWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(DpSize(250.dp, 50.dp)))

    @Composable
    override fun Content(state: WidgetState) {
        val colors = WidgetColors(state.theme)
        val context = LocalContext.current
        val description = context.getString(R.string.widgets_progress_a11y, state.total, state.goal, state.percent)
        WidgetCard(colors, padding = 6.dp) {
            Column(
                GlanceModifier.fillMaxSize().padding(horizontal = 7.dp).semantics { contentDescription = description },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        context.getString(R.string.widgets_total_percent, state.total, state.percent),
                        style = TextStyle(colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.defaultWeight())
                    Text(
                        if (state.goalReached) {
                            context.getString(R.string.widgets_goal_reached)
                        } else {
                            context.getString(R.string.widgets_remaining, state.remaining)
                        },
                        style = TextStyle(colors.textMuted, fontSize = 12.sp),
                        maxLines = 1,
                    )
                }
                Spacer(GlanceModifier.height(4.dp))
                LinearProgressIndicator(
                    progress = state.progress,
                    modifier = GlanceModifier.fillMaxWidth().height(7.dp).cornerRadius(4.dp),
                    color = if (state.goalReached) colors.success else colors.primary,
                    backgroundColor = colors.track,
                )
            }
        }
    }
}

/** Receiver for [ProgressWidget]. */
class ProgressWidgetReceiver : WateriWidgetReceiver() {
    override val glanceAppWidget = ProgressWidget()
}
