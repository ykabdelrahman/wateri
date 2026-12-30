package com.wateri.app.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.wateriSelectable
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.theme.capFontScale

/** Text stays visible even on inactive tabs. The tinted shape and semantics both mark the current tab. */
@Composable
fun WateriBottomBar(
    current: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    Column(
        modifier.fillMaxWidth().background(colors.card).navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(thickness = 1.dp, color = colors.divider)
        Row(
            Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopLevelDestination.entries.forEach { tab ->
                NavigationTab(tab, current, onSelect, Modifier.weight(1f))
            }
        }
    }
}

/** Preserve vertical space for the tracker and charts when the window is wide. */
@Composable
internal fun WateriNavigationRail(
    current: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    Row(modifier.fillMaxHeight().background(colors.card)) {
        Column(
            Modifier.fillMaxHeight().width(88.dp).systemBarsPadding().verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp).selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            TopLevelDestination.entries.forEach { tab ->
                NavigationTab(tab, current, onSelect, Modifier.fillMaxWidth())
            }
        }
        VerticalDivider(thickness = 1.dp, color = colors.divider)
    }
}

@Composable
private fun NavigationTab(
    tab: TopLevelDestination,
    current: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier,
) {
    val colors = WateriTheme.colors
    val active = tab == current
    val tint by animateColorAsState(
        if (active) colors.primary else colors.textMuted,
        WateriTheme.motion.fast(),
        label = "tab",
    )
    val fill by animateColorAsState(
        if (active) colors.primaryContainer else Color.Transparent,
        WateriTheme.motion.fast(),
        label = "indicator",
    )
    Column(
        modifier.heightIn(min = 58.dp)
            .wateriSelectable(active, role = Role.Tab, onClick = { onSelect(tab) }),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(50.dp, 30.dp).background(fill, WateriTheme.shapes.pill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(tab.icon), null, Modifier.size(23.dp), tint)
        }
        Text(
            stringResource(tab.label),
            style = WateriTheme.typography.caption.capFontScale(1.3f),
            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = tint,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
