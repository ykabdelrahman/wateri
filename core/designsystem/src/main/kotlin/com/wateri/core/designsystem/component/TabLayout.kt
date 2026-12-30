package com.wateri.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Place a tab's controls above its scrolling content on phones. Give them their own scrolling
 * column on a wide display so the chart, badge list or settings remain usable in landscape.
 */
@Composable
fun TabLayout(
    modifier: Modifier = Modifier,
    columnWidth: Dp = 680.dp,
    controls: @Composable (wide: Boolean) -> Unit,
    content: @Composable (wide: Boolean) -> Unit,
) {
    BoxWithConstraints(
        modifier.fillMaxSize().background(WateriTheme.colors.background).statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val wide = maxWidth >= 940.dp || (maxWidth >= 610.dp && maxWidth > maxHeight)
        if (wide) {
            Row(Modifier.widthIn(max = 1120.dp).fillMaxSize()) {
                Column(
                    Modifier.weight(0.46f).fillMaxHeight().verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp),
                ) {
                    controls(true)
                }
                Box(Modifier.weight(0.54f).fillMaxHeight()) { content(true) }
            }
        } else {
            Column(Modifier.widthIn(max = columnWidth).fillMaxSize()) {
                controls(false)
                Box(Modifier.fillMaxWidth().weight(1f)) { content(false) }
            }
        }
    }
}
