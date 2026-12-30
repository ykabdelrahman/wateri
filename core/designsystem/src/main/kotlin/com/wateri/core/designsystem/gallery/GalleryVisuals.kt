package com.wateri.core.designsystem.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.EmptyState
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.sound.LocalSoundPlayer
import com.wateri.core.designsystem.sound.WateriSound
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.FillLayer
import com.wateri.core.designsystem.visual.HydrationRing
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.LottieAsset
import com.wateri.core.designsystem.visual.RingSegment
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.designsystem.visual.WateriLottie
import com.wateri.core.designsystem.visual.WaveFill
import com.wateri.core.model.appearance.CharacterId
import kotlin.math.roundToInt

private val Smoothie = Color(0xFF4CAF50)
private val Tea = Color(0xFFF5A623)

@Composable
internal fun VisualSections(onCelebrate: () -> Unit) {
    val c = WateriTheme.colors
    val sounds = LocalSoundPlayer.current
    var progress by remember { mutableFloatStateOf(0.34f) }
    var grouped by remember { mutableStateOf(true) }
    var tilt by remember { mutableFloatStateOf(0f) }
    val layers = if (grouped) {
        listOf(FillLayer(c.water, 0.55f), FillLayer(Smoothie, 0.3f), FillLayer(Tea, 0.15f))
    } else {
        listOf(FillLayer(c.water, 1f))
    }
    GallerySection("Water fill") {
        Lagoon(Modifier.fillMaxWidth().height(200.dp).clip(WateriTheme.shapes.large)) {
            Row(
                Modifier.fillMaxWidth().align(Alignment.Center),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaterFillCharacter(progress, layers, Modifier.fillMaxWidth(0.46f), CharacterId.DEFAULT, { tilt })
                WaterFillCharacter(progress, layers, Modifier.fillMaxWidth(0.86f), CharacterId("female2"), { tilt })
            }
        }
        Text("Level ${(progress * 100).roundToInt()}%", style = WateriTheme.typography.labelSmall, color = c.textMuted)
        Slider(progress, { progress = it })
        Text("Tilt ${tilt.roundToInt()}°", style = WateriTheme.typography.labelSmall, color = c.textMuted)
        Slider(tilt, { tilt = it }, valueRange = -30f..30f)
        WateriCard { ToggleRow("Group fill by type", checked = grouped, onCheckedChange = { grouped = it }) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton("+250 ml", onClick = {
                progress = (progress + 0.09f).coerceAtMost(1f)
                sounds.play(WateriSound.POUR)
            })
            SecondaryButton("Undo", onClick = {
                progress = (progress - 0.09f).coerceAtLeast(0f)
                sounds.play(WateriSound.UNDO)
            })
        }
        WaveFill(progress, layers, Modifier.size(72.dp), shape = WateriTheme.shapes.large)
    }
    CharacterSection(progress, layers, tilt)
    GallerySection("Ring") {
        HydrationRing(
            segments = layers.map { RingSegment(it.color, it.fraction * progress) },
            modifier = Modifier.width(220.dp).align(Alignment.CenterHorizontally),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${(progress * 100).roundToInt()}%",
                    style = WateriTheme.typography.labelSmall,
                    color = c.textMuted,
                )
                Text("${(progress * 2700).roundToInt()} ml", style = WateriTheme.typography.numberLarge, color = c.text)
            }
        }
    }
    GallerySection("Companions & celebration") {
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            listOf("beach0", "animal0", "alien0", "relaxed0").forEach {
                WaterFillCharacter(0f, emptyList(), Modifier.width(64.dp), CharacterId(it))
            }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LottieAsset(WateriLottie.shine, Modifier.size(160.dp), iterations = Int.MAX_VALUE)
            WaterFillCharacter(0f, emptyList(), Modifier.width(116.dp))
        }
        PillButton("Celebrate", onClick = {
            onCelebrate()
            sounds.play(WateriSound.WIN)
        })
        EmptyState(
            title = "No drinks yet today",
            message = "Your first glass sets the tone. Log it and watch the level rise.",
            actionLabel = "Log a drink",
        )
    }
}
