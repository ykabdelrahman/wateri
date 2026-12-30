package com.wateri.feature.widgets.cup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.wateri.core.common.text.DrinkNames
import com.wateri.core.designsystem.icon.DrinkPainter
import com.wateri.core.designsystem.icon.bitmap
import com.wateri.feature.widgets.R
import com.wateri.feature.widgets.state.WidgetCup
import com.wateri.feature.widgets.state.WidgetState
import com.wateri.feature.widgets.ui.LogCupAction
import com.wateri.feature.widgets.ui.WateriGlanceWidget
import com.wateri.feature.widgets.ui.WidgetCard
import com.wateri.feature.widgets.ui.WidgetColors
import com.wateri.feature.widgets.ui.isNight
import com.wateri.feature.widgets.update.WateriWidgetReceiver

/** Cup widget (2×2, 4×2): today's total, percent and remaining over one-tap cup buttons. */
class CupWidget : WateriGlanceWidget() {
    override val sizeMode = SizeMode.Exact

    @Composable
    override fun Content(state: WidgetState) {
        val colors = WidgetColors(state.theme)
        val context = LocalContext.current
        val size = LocalSize.current
        val wide = size.width >= WIDE.width
        val roomy = size.height >= 148.dp && size.width >= 144.dp
        WidgetCard(colors, padding = if (roomy) 11.dp else 5.dp) {
            Column(GlanceModifier.fillMaxSize()) {
                Row(
                    GlanceModifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        state.total,
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            colors.text,
                            fontSize = if (roomy) 18.sp else 14.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        context.getString(R.string.widgets_percent, state.percent),
                        style = TextStyle(
                            colors.primary,
                            fontSize = if (roomy) 14.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Text(
                    if (state.goalReached) {
                        context.getString(R.string.widgets_goal_reached)
                    } else {
                        context.getString(R.string.widgets_remaining, state.remaining)
                    },
                    modifier = GlanceModifier.padding(horizontal = 4.dp),
                    style = TextStyle(colors.textMuted, fontSize = if (roomy) 13.sp else 11.sp),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(3.dp))
                LinearProgressIndicator(
                    progress = state.progress,
                    modifier = GlanceModifier.fillMaxWidth().height(5.dp).cornerRadius(3.dp),
                    color = if (state.goalReached) colors.success else colors.primary,
                    backgroundColor = colors.track,
                )
                Spacer(GlanceModifier.height(if (roomy) 10.dp else 4.dp))
                CupRow(
                    state.cups.take(if (wide) MAX_WIDE else MAX_SMALL),
                    colors,
                    roomy,
                    GlanceModifier.defaultWeight(),
                )
            }
        }
    }

    companion object {
        val SMALL = DpSize(110.dp, 110.dp)
        val WIDE = DpSize(250.dp, 110.dp)
        private const val MAX_SMALL = 2
        private const val MAX_WIDE = 4
    }
}

@Composable
private fun CupRow(cups: List<WidgetCup>, colors: WidgetColors, roomy: Boolean, modifier: GlanceModifier) {
    val context = LocalContext.current
    if (cups.isEmpty()) {
        Text(context.getString(R.string.widgets_no_cups), style = TextStyle(colors.textMuted, fontSize = 12.sp))
        return
    }
    Row(modifier.fillMaxWidth()) {
        cups.forEachIndexed { index, cup ->
            if (index > 0) Spacer(GlanceModifier.width(4.dp))
            CupButton(cup, colors, roomy, GlanceModifier.defaultWeight())
        }
    }
}

@Composable
private fun CupButton(cup: WidgetCup, colors: WidgetColors, roomy: Boolean, modifier: GlanceModifier) {
    val context = LocalContext.current
    val description = context.getString(
        R.string.widgets_log_cup_a11y,
        DrinkNames.localized(context.resources, cup.name),
        cup.volume,
    )
    val night = colors.dark(context.isNight())
    val iconSize = if (roomy) 42 else 26
    val size = (iconSize * context.resources.displayMetrics.density).toInt().coerceAtLeast(1)
    val bitmap = remember(cup, night, size) {
        DrinkPainter(cup.icon, cup.tallWater).bitmap(size, Color(cup.color), night)
    }
    Column(
        modifier
            .fillMaxHeight()
            .cornerRadius(14.dp)
            .background(colors.cup(Color(cup.color)))
            .clickable(actionRunCallback<LogCupAction>(actionParametersOf(LogCupAction.CupId to cup.id)))
            .padding(vertical = 2.dp)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            ImageProvider(bitmap),
            contentDescription = null,
            modifier = GlanceModifier.size(iconSize.dp),
        )
        Text(
            cup.volume,
            style = TextStyle(colors.text, fontSize = if (roomy) 13.sp else 11.sp, fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
    }
}

/** Receiver for [CupWidget]. */
class CupWidgetReceiver : WateriWidgetReceiver() {
    override val glanceAppWidget = CupWidget()
}
