package com.wateri.feature.home.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Measure the tray and header at their natural height (including enlarged text) before giving
 * the illustration the remaining space. Short screens scroll as a unit. The tray overlaps only
 * the decorative foreground of the lagoon.
 */
@Composable
internal fun HeroScrollColumn(
    top: @Composable () -> Unit,
    hero: @Composable () -> Unit,
    bottom: @Composable () -> Unit,
    notice: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    minHeroHeight: Dp = 198.dp,
) {
    BoxWithConstraints(modifier) {
        val viewport = constraints.maxHeight
        val scroll = rememberScrollState()
        Layout(
            contents = listOf({ Column { top() } }, hero, { Column { bottom() } }, { Box { notice() } }),
            modifier = Modifier.verticalScroll(scroll),
        ) { (header, middle, tray, overlay), constraints ->
            val width = constraints.maxWidth
            val natural = Constraints.fixedWidth(width)
            val head = header.single().measure(natural)
            val foot = tray.single().measure(natural)
            val message = overlay.single().measure(natural.copy(maxHeight = viewport))
            val overlap = minOf(24.dp.roundToPx(), foot.height)
            val height = maxOf(minHeroHeight.roundToPx(), viewport - head.height - foot.height + overlap)
            val scene = middle.single().measure(Constraints.fixed(width, height))
            val y = head.height + height - overlap
            layout(width, y + foot.height) {
                head.place(0, 0)
                scene.place(0, head.height)
                foot.place(0, y)
                // Anchor Undo above the tray. Keep it in reach when the whole scene scrolls.
                val topEdge = scroll.value
                val bottomEdge = topEdge + viewport - message.height
                message.place(0, (y - message.height).coerceIn(topEdge, bottomEdge))
            }
        }
    }
}
