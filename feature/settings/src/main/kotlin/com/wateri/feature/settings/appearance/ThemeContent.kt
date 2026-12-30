package com.wateri.feature.settings.appearance

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SectionHeader
import com.wateri.core.designsystem.component.SegmentedTabs
import com.wateri.core.designsystem.component.wateriSelectable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.ThemeAccent
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.theme.WateriThemes
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.ThemeId
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.SettingsScaffold

/** Theme: live preview of the choice, four accent swatches and System / Light / Dark. */
@Composable
internal fun ThemeContent(
    state: PreferencesUiState,
    onTheme: (ThemeId) -> Unit,
    onDarkMode: (DarkMode) -> Unit,
    onBack: () -> Unit,
) {
    val settings = state.settings
    SettingsScaffold(stringResource(R.string.settings_theme), onBack) {
        ThemePreviewCard(
            settings.themeId,
            settings.darkMode,
            state.profile,
            layout = settings.homeLayout,
            colorFill = settings.colorFill,
        )
        SectionHeader(stringResource(R.string.settings_theme_colour))
        val columns = if (LocalDensity.current.fontScale < 1.5f) 2 else 1
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            WateriThemes.all.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { accent ->
                        ThemeSwatch(accent, accent.id == settings.themeId, { onTheme(accent.id) }, Modifier.weight(1f))
                    }
                }
            }
        }
        SectionHeader(stringResource(R.string.settings_dark_mode))
        val modes = DarkMode.entries
        SegmentedTabs(
            options = modes.map { stringResource(AppearanceLabels.darkMode(it)) },
            selectedIndex = modes.indexOf(settings.darkMode),
            onSelect = { onDarkMode(modes[it]) },
        )
    }
}

@Composable
private fun ThemeSwatch(accent: ThemeAccent, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = WateriTheme.colors
    val edge by animateColorAsState(
        if (selected) colors.primary else colors.divider,
        WateriTheme.motion.fast(),
        label = "swatch",
    )
    val shape = WateriTheme.shapes.medium
    Row(
        modifier
            .wateriSelectable(selected, role = Role.RadioButton, onClick = onClick)
            .border(if (selected) 2.dp else 1.dp, edge, shape)
            .background(if (selected) colors.primaryContainer else colors.card, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(38.dp).clip(WateriTheme.shapes.circle)
                .background(Brush.verticalGradient(listOf(accent.gradientStart, accent.gradientEnd))),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Icon(painterResource(WateriIcons.Ui.check), null, Modifier.size(20.dp), tint = Color.White)
        }
        Text(
            stringResource(accent.nameRes),
            style = WateriTheme.typography.label,
            color = if (selected) colors.primary else colors.text,
            modifier = Modifier.weight(1f),
        )
    }
}
