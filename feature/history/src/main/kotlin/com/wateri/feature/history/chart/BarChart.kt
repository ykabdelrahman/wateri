package com.wateri.feature.history.chart

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Hand-drawn column chart: recessive hairline grid with round ticks, ≤ 30 dp columns with rounded
 * caps on a square baseline, a dashed goal threshold, and an optional running-total line with a ringed end dot.
 * Columns grow from the baseline when [animationKey] changes; tap a column for its value (tap again to clear).
 * Screen readers get [description] instead of the drawing.
 */
@Composable
fun BarChart(model: BarChartModel, description: String, animationKey: Any, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val typography = WateriTheme.typography
    val motion = WateriTheme.motion
    val measurer = rememberTextMeasurer()
    val grow = remember(animationKey) { Animatable(if (motion.reduced) 1f else 0f) }
    LaunchedEffect(animationKey) { grow.animateTo(1f, tween(GROW_MS, easing = motion.easeOut)) }
    var selected by remember(animationKey) { mutableStateOf<Int?>(null) }

    val tickStyle = typography.caption.copy(color = colors.textMuted)
    val emphasisStyle = tickStyle.copy(color = colors.text, fontWeight = FontWeight.Bold)
    val tipStyle = typography.labelSmall.copy(color = colors.card)
    val ticks = remember(model, measurer, tickStyle) { model.tickLabels.map { measurer.measure(it, tickStyle) } }
    val axis = remember(model, measurer, tickStyle, emphasisStyle) {
        model.labels.mapIndexed { index, text ->
            text?.let { measurer.measure(it, if (index == model.emphasis) emphasisStyle else tickStyle) }
        }
    }
    val axisWidths = remember(axis) { axis.map { it?.size?.width } }
    val density = LocalDensity.current
    val gap = with(density) { 10.dp.toPx() }
    val gutter = (ticks.maxOfOrNull { it.size.width } ?: 0) + gap
    // The x-axis strip grows with the font size instead of the labels spilling below the canvas.
    val axisHeight = with(density) { maxOf(22.dp, (axis.maxOfOrNull { it?.size?.height ?: 0 } ?: 0).toDp() + 8.dp) }
    val hasLine = model.line.isNotEmpty()
    val barColor = if (hasLine) colors.water else colors.primary

    Canvas(
        modifier
            .fillMaxWidth()
            .height(PLOT_HEIGHT + axisHeight)
            .clearAndSetSemantics { contentDescription = description }
            .pointerInput(model) {
                detectTapGestures { offset ->
                    val band = (size.width - gutter) / model.values.size.toFloat()
                    val index = ((offset.x - gutter) / band).toInt()
                    selected = index.takeIf { it in model.values.indices && it != selected && model.values[it] > 0.0 }
                }
            },
    ) {
        val plot = Plot(left = gutter, top = 30.dp.toPx(), right = size.width, bottom = size.height - axisHeight.toPx())
        if (plot.width <= 0 || model.values.isEmpty()) return@Canvas
        val band = plot.width / model.values.size
        fun y(value: Double) = plot.bottom - model.scale.fraction(value) * plot.height

        model.scale.ticks.forEachIndexed { index, tick ->
            val ty = y(tick)
            drawLine(colors.divider, Offset(plot.left, ty), Offset(plot.right, ty), 1.dp.toPx())
            val label = ticks[index]
            drawText(label, topLeft = Offset(plot.left - 8.dp.toPx() - label.size.width, ty - label.size.height / 2f))
        }

        val barWidth = (band * 0.65f).coerceIn(2.dp.toPx(), 30.dp.toPx())
        selected?.let { index ->
            val cx = plot.left + (index + 0.5f) * band
            drawLine(
                colors.primary.copy(alpha = 0.15f),
                Offset(cx, plot.top),
                Offset(cx, plot.bottom),
                barWidth + 4.dp.toPx(),
            )
        }
        model.values.forEachIndexed { index, value ->
            if (value <= 0.0) return@forEachIndexed
            val height = (plot.bottom - y(value)) * grow.value
            val left = plot.left + band * index + (band - barWidth) / 2f
            val alpha = if (selected == null || selected == index) 1f else 0.35f
            drawColumn(left, plot.bottom - height, barWidth, height, barColor.copy(alpha = barColor.alpha * alpha))
        }

        model.goal?.takeIf { it > 0.0 }?.let { goal ->
            val gy = y(goal)
            drawLine(
                colors.text.copy(alpha = 0.55f),
                Offset(plot.left, gy),
                Offset(plot.right, gy),
                1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
            )
            model.goalLabel?.let { text ->
                val measured = measurer.measure(text, tickStyle)
                // Keep the label off every mark at full height (columns, running total, its end dot).
                val columns = model.values.mapIndexedNotNull { index, value ->
                    if (value <= 0.0) return@mapIndexedNotNull null
                    val left = plot.left + band * index + (band - barWidth) / 2f
                    Rect(left, y(value), left + barWidth, plot.bottom)
                }
                val line = GoalLabelPlacement.lineMarks(runningPoints(model.line, plot, band, ::y), 6.dp.toPx())
                val spot = GoalLabelPlacement.place(
                    Rect(plot.left, plot.top, plot.right, plot.bottom),
                    gy,
                    Size(measured.size.width.toFloat(), measured.size.height.toFloat()),
                    2.dp.toPx(),
                    columns + line,
                )
                if (spot != null) drawText(measured, topLeft = spot)
            }
        }

        if (hasLine) drawRunningTotal(model.line, plot, band, ::y, grow.value, colors.primary, colors.card)

        AxisLabels.positions(axisWidths, band, gap).forEach { (index, offset) ->
            val measured = axis[index] ?: return@forEach
            drawText(measured, topLeft = Offset(plot.left + offset, plot.bottom + 6.dp.toPx()))
        }

        selected?.let { index ->
            val padH = 8.dp.toPx()
            val tip = measurer.measure(
                model.tooltips[index],
                tipStyle,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                constraints = Constraints(maxWidth = (size.width - 2 * padH).toInt().coerceAtLeast(1)),
            )
            val boxSize = Size(tip.size.width + padH * 2, tip.size.height + 6.dp.toPx())
            val centre = plot.left + band * index + band / 2f
            val left = (centre - boxSize.width / 2f).coerceIn(0f, maxOf(0f, size.width - boxSize.width))
            drawRoundRect(colors.text, Offset(left, 0f), boxSize, CornerRadius(boxSize.height / 2f))
            drawText(tip, topLeft = Offset(left + padH, 3.dp.toPx()))
        }
    }
}

private class Plot(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
}

/** A column with a rounded data end and a square foot on the baseline. */
private fun DrawScope.drawColumn(left: Float, top: Float, width: Float, height: Float, color: Color) {
    if (height <= 0f) return
    val radius = CornerRadius(minOf(9.dp.toPx(), width / 2f, height))
    val path = Path().apply {
        addRoundRect(
            RoundRect(left, top, left + width, top + height, radius, radius, CornerRadius.Zero, CornerRadius.Zero),
        )
    }
    drawPath(
        path,
        Brush.verticalGradient(
            listOf(color, color.copy(alpha = color.alpha * 0.58f)),
            startY = top,
            endY = top + height,
        ),
    )
}

/** Running total vertices at full height: from the baseline at the left, then each hour's end. */
private fun runningPoints(line: List<Double>, plot: Plot, band: Float, y: (Double) -> Float): List<Offset> =
    if (line.isEmpty()) {
        emptyList()
    } else {
        listOf(Offset(plot.left, plot.bottom)) +
            line.mapIndexed { index, value -> Offset(plot.left + band * (index + 1), y(value)) }
    }

/** Running total stepping through each hour's end, a 10 % wash beneath, and a ringed dot at "now". */
private fun DrawScope.drawRunningTotal(
    line: List<Double>,
    plot: Plot,
    band: Float,
    y: (Double) -> Float,
    grow: Float,
    color: Color,
    surface: Color,
) {
    val points = runningPoints(line, plot, band, y).map { Offset(it.x, plot.bottom - (plot.bottom - it.y) * grow) }
    val stroke = Path().apply {
        moveTo(points.first().x, points.first().y)
        points.drop(1).forEach { lineTo(it.x, it.y) }
    }
    val area = Path().apply {
        addPath(stroke)
        lineTo(points.last().x, plot.bottom)
        close()
    }
    drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.21f), color.copy(alpha = 0.01f))))
    drawPath(stroke, color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    val end = points.last()
    drawCircle(surface, radius = 6.dp.toPx(), center = end)
    drawCircle(color, radius = 4.dp.toPx(), center = end)
}

private const val GROW_MS = 600
private val PLOT_HEIGHT = 178.dp
