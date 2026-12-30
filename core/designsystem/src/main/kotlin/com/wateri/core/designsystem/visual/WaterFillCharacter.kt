package com.wateri.core.designsystem.visual

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.CharacterId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * A sleeping device, off-screen picker tiles and reduced motion need no idle frames. While it does move, only the
 * water, eyes and swinging details are drawn again; the rest of the artwork stays in textures.
 */
@Composable
fun WaterFillCharacter(
    progress: Float,
    layers: List<FillLayer>,
    modifier: Modifier = Modifier,
    character: CharacterId = CharacterId.DEFAULT,
    tiltDegrees: () -> Float = { 0f },
    idleWave: Boolean = true,
) {
    val live = idleWave && !WateriTheme.motion.reduced
    val onScreen = rememberOnScreen()
    val running = live && onScreen.value
    val water = rememberWaterMotion(progress, tiltDegrees, running && progress > 0f)
    val bob = rememberIdleLoop(4600, running)
    val blink = remember(bob) {
        derivedStateOf { (1f - abs(bob.floatValue - 0.82f) * 46f).coerceIn(0f, 1f) }
    }
    val painter = remember(character) { CompanionPainter(character) }
    // Callers often pass an equal list in a new instance; that must not rebuild the textures.
    val pour by rememberUpdatedState(layers)
    val filled by remember(water) { derivedStateOf { water.level > 0f && pour.isNotEmpty() } }
    val resources = LocalResources.current
    Spacer(
        modifier
            .aspectRatio(CompanionPainter.ASPECT)
            .then(if (live) Modifier.trackOnScreen(onScreen) else Modifier)
            .semantics {
                contentDescription =
                    resources.getString(R.string.ds_hydration_a11y, PercentFormatter.format(progress.toDouble()))
                progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
            }
            .graphicsLayer {
                // Always a layer, so that a frame here redraws nothing around it. If nothing moves it is one texture.
                if (!live) compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawWithCache {
                val stills = if (live) painter.stills(this, filled) else emptyList()
                onDrawBehind {
                    val moving = live && onScreen.value
                    // Bob here rather than on the layer: moving a layer reports a new position on every frame.
                    val lift = if (moving) (sin(bob.floatValue * 2.0 * PI) * size.height * 0.015).toFloat() else 0f
                    translate(top = lift) {
                        painter.draw(
                            this,
                            stills,
                            progress = water.level,
                            layers = pour,
                            phase = water.phase,
                            tilt = water.tilt,
                            amplitude = water.amplitude(5f),
                            blink = if (moving) blink.value else 0f,
                            swing = if (moving) sin(bob.floatValue * 2.0 * PI - 0.63).toFloat() else 0f,
                        )
                    }
                }
            },
    )
}

@ThemePreviews
@Composable
private fun WaterFillCharacterPreview() = PreviewSurface {
    val colors = WateriTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CharacterSilhouettes.ids.take(3).forEachIndexed { index, id ->
            WaterFillCharacter(
                progress = index * 0.5f,
                layers = listOf(FillLayer(colors.water, 2f), FillLayer(Color(0xFFFFAD62), 1f)),
                character = id,
                modifier = Modifier.width(96.dp),
            )
        }
    }
}
