package com.wateri.feature.settings.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R as DesignR
import com.wateri.core.designsystem.component.wateriSelectable
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.profile.Profile
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.Decorative

@Composable
internal fun LayoutPicker(
    selected: HomeLayout,
    colorFill: Boolean,
    onSelect: (HomeLayout) -> Unit,
    profile: Profile = ProfileDefaults.PROFILE,
) {
    Decorative(Modifier.fillMaxWidth()) {
        LayoutPreview(selected, colorFill, profile)
    }
    Row(
        Modifier.fillMaxWidth().selectableGroup().padding(top = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HomeLayout.entries.forEach { layout ->
            LayoutTile(layout, layout == selected, { onSelect(layout) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LayoutTile(layout: HomeLayout, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = WateriTheme.colors
    val shape = WateriTheme.shapes.medium
    val icon = when (layout) {
        HomeLayout.CHARACTER -> DesignR.drawable.ui_face
        HomeLayout.RING -> R.drawable.settings_ic_ring
        HomeLayout.GRID -> R.drawable.settings_ic_grid
    }
    Column(
        modifier.heightIn(min = 88.dp)
            .wateriSelectable(selected, role = Role.RadioButton, onClick = onClick)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.divider, shape)
            .background(if (selected) colors.primaryContainer else colors.card, shape)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(icon),
            null,
            Modifier.size(26.dp),
            tint = if (selected) colors.primary else colors.textMuted,
        )
        Text(
            stringResource(AppearanceLabels.layout(layout)),
            style = WateriTheme.typography.labelSmall,
            color = if (selected) colors.primary else colors.text,
            textAlign = TextAlign.Center,
        )
    }
}
