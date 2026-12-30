package com.wateri.core.designsystem.visual

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.wateriSelectable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.CharacterId

/** Selectable portrait for setup and profile. Say the name and species, never the sample level. */
@Composable
fun CompanionTile(
    id: CharacterId,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    level: Float = 0f,
) {
    val colors = WateriTheme.colors
    val shape = WateriTheme.shapes.medium
    val border by animateColorAsState(
        if (selected) colors.primary else colors.divider,
        WateriTheme.motion.fast(),
        label = "tile",
    )
    val info = CompanionNames[id]
    val name = stringResource(info.name)
    val kind = stringResource(info.kind)
    Box(
        modifier
            .wateriSelectable(selected, role = Role.RadioButton, onClick = onClick)
            .clip(shape)
            .background(if (selected) colors.primaryContainer else colors.card)
            .border(if (selected) 2.dp else 1.dp, border, shape)
            .semantics { contentDescription = kind },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 14.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val painter = remember(id) { CompanionPainter(id) }
            val layers = remember(colors.water) { listOf(FillLayer(colors.water, 1f)) }
            // A texture, so that scrolling the grid moves the portrait instead of rasterising it again.
            val still = Modifier.graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            Canvas(Modifier.fillMaxWidth().aspectRatio(CompanionPainter.ASPECT).then(still)) {
                painter.draw(this, level, layers)
            }
            Text(
                name,
                style = WateriTheme.typography.labelSmall,
                color = if (selected) colors.primary else colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        if (selected) {
            Icon(
                painterResource(WateriIcons.Ui.check),
                null,
                Modifier.align(Alignment.TopEnd).padding(5.dp).size(19.dp)
                    .background(colors.primary, WateriTheme.shapes.circle).padding(3.dp),
                colors.onPrimary,
            )
        }
    }
}
