package com.wateri.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Segmented control: equal-width options on a muted track with a sliding thumb
 * (kg/lbs, D/W/M/Y, All/Achieved). The thumb glides with the standard ease-out and labels
 * cross-fade. That slide is the only tap feedback: no ripple and no press scale, so no "shadow tab".
 */
@Composable
fun SegmentedTabs(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    require(options.isNotEmpty()) { "SegmentedTabs needs at least one option" }
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val density = LocalDensity.current
    // A fixed height (the thumb fills it) that still grows with the system font size.
    val labelHeight = with(LocalDensity.current) { WateriTheme.typography.labelSmall.lineHeight.toDp() }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(maxOf(48.dp, labelHeight + 24.dp))
            .clip(WateriTheme.shapes.medium)
            .background(colors.surfaceVariant)
            .padding(4.dp),
    ) {
        // Equal segments, but never narrower than the widest label: at large text the tabs scroll sideways
        // instead of truncating to "We…".
        val measurer = rememberTextMeasurer()
        val labelStyle = WateriTheme.typography.labelSmall
        val widest = remember(options, labelStyle, density) {
            with(density) { options.maxOf { measurer.measure(it, labelStyle, maxLines = 1).size.width }.toDp() }
        }
        val segment = maxOf(maxWidth / options.size, widest + LabelPadding * 2)
        val scroll = rememberScrollState()
        LaunchedEffect(selectedIndex, segment) {
            if (segment * options.size > maxWidth) {
                val centred = segment * selectedIndex - (maxWidth - segment) / 2
                scroll.animateScrollTo(with(density) { centred.roundToPx() })
            }
        }
        val thumbOffset by animateDpAsState(segment * selectedIndex, motion.standard(), label = "thumb")
        Box(Modifier.horizontalScroll(scroll).width(segment * options.size).fillMaxHeight()) {
            Box(
                Modifier
                    .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                    .width(segment)
                    .fillMaxHeight()
                    .clip(WateriTheme.shapes.small)
                    .background(colors.primary),
            )
            Row(Modifier.fillMaxWidth().selectableGroup()) {
                options.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    val textColor by animateColorAsState(
                        if (selected) colors.onPrimary else colors.textMuted,
                        motion.fast(),
                        label = "tabText",
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .wateriSelectable(
                                selected = selected,
                                role = Role.Tab,
                                pressedScale = 1f,
                                onClick = { onSelect(index) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            style = WateriTheme.typography.labelSmall,
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = LabelPadding),
                        )
                    }
                }
            }
        }
    }
}

private val LabelPadding = 6.dp

@ThemePreviews
@Composable
private fun SegmentedTabsPreview() = PreviewSurface {
    Column {
        SegmentedTabs(listOf("kg", "lbs"), selectedIndex = 0, onSelect = {})
        Spacer(Modifier.height(12.dp))
        SegmentedTabs(listOf("D", "W", "M", "Y"), selectedIndex = 2, onSelect = {})
    }
}
