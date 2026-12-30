package com.wateri.feature.onboarding.step

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.FillLayer
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.designsystem.visual.WateriMark
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.onboarding.R

@Composable
internal fun Friend(id: CharacterId, modifier: Modifier = Modifier, fill: Float = 0f) {
    WaterFillCharacter(
        progress = fill,
        layers = listOf(FillLayer(WateriTheme.colors.water, 1f)),
        character = id,
        modifier = modifier.clearAndSetSemantics {},
    )
}

@Composable
internal fun WelcomeStep(modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    BoxWithConstraints(modifier) {
        val sceneHeight = (maxHeight * 0.64f).coerceIn(230.dp, 620.dp)
        val markSize = minOf(230.dp, maxWidth * 0.53f, sceneHeight * 0.5f)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Lagoon(Modifier.fillMaxWidth().height(sceneHeight)) {
                WateriMark(Modifier.align(Alignment.Center).width(markSize))
                Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(34.dp)) {
                    val w = size.width
                    val h = size.height
                    drawPath(
                        Path().apply {
                            moveTo(0f, 0.56f * h)
                            cubicTo(w * 0.28f, -h, w * 0.56f, 1.72f * h, w, h * 0.28f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        },
                        colors.background,
                    )
                }
            }
            Spacer(Modifier.height((this@BoxWithConstraints.maxHeight - sceneHeight).coerceIn(0.dp, 28.dp)))
            StepHeader(
                stringResource(R.string.onboarding_welcome_title),
                stringResource(R.string.onboarding_welcome_body),
                Modifier.padding(horizontal = 8.dp),
                centered = true,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun WelcomeStepPreview() = PreviewSurface { WelcomeStep() }
