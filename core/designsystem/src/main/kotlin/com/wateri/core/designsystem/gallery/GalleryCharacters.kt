package com.wateri.core.designsystem.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.CharacterSilhouettes
import com.wateri.core.designsystem.visual.CompanionNames
import com.wateri.core.designsystem.visual.FillLayer
import com.wateri.core.designsystem.visual.Habitat
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.WaterFillCharacter

/** Every bundled companion at home, sharing the water-fill section's level and tilt. */
@Composable
internal fun CharacterSection(progress: Float, layers: List<FillLayer>, tilt: Float) {
    val c = WateriTheme.colors
    GallerySection("Companions (${CharacterSilhouettes.ids.size})") {
        Habitat.entries.forEach { habitat ->
            val ids = CharacterSilhouettes.ids.filter { CharacterSilhouettes.forId(it).habitat == habitat }
            if (ids.isEmpty()) return@forEach
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    habitat.name.lowercase().replaceFirstChar { it.uppercase() },
                    style = WateriTheme.typography.labelSmall,
                    color = c.textMuted,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    itemVerticalAlignment = Alignment.Bottom,
                ) {
                    ids.forEach { id ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Lagoon(
                                Modifier.width(136.dp).height(100.dp).clip(WateriTheme.shapes.medium),
                                character = id,
                            ) {
                                WaterFillCharacter(
                                    progress,
                                    layers,
                                    Modifier.width(92.dp).align(Alignment.Center),
                                    id,
                                    { tilt },
                                    idleWave = false,
                                )
                            }
                            Text(
                                stringResource(CompanionNames[id].name),
                                style = WateriTheme.typography.labelSmall,
                                color = c.text,
                            )
                        }
                    }
                }
            }
        }
    }
}
