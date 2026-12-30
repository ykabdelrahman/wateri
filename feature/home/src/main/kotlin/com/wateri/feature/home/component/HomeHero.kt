package com.wateri.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.theme.capFontScale
import com.wateri.core.designsystem.visual.CompanionNames
import com.wateri.core.designsystem.visual.FillLayer
import com.wateri.core.designsystem.visual.HydrationRing
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.RingSegment
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.feature.home.FillBand
import com.wateri.feature.home.HomeUiState
import com.wateri.feature.home.R

@Composable
internal fun List<FillBand>.toLayers(): List<FillLayer> {
    val water = WateriTheme.colors.water
    return remember(this, water) {
        map { FillLayer(it.colorHex?.let { hex -> DrinkPalette.parseHex(hex, water) } ?: water, it.fraction) }
    }
}

@Composable
internal fun DailyAmount(state: HomeUiState, compact: Boolean = false) {
    val colors = WateriTheme.colors
    val t = WateriTheme.typography
    val locale = LocalConfiguration.current.locales[0]
    val goal = VolumeFormatter.format(state.goal, state.unit, locale)
    val number = VolumeFormatter.formatNumber(state.total, state.unit, locale)
    val description = stringResource(
        R.string.home_progress_a11y,
        VolumeFormatter.format(state.total, state.unit, locale),
        goal,
        PercentFormatter.format(state.percent / 100.0, locale),
    )
    Column(
        Modifier.fillMaxWidth().padding(top = if (compact) 0.dp else 10.dp)
            .clearAndSetSemantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(state.progress, 0f..1f)
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val numberStyle = when {
            compact && number.length >= 6 -> t.headline
            compact || number.length >= 7 -> t.numberLarge
            else -> t.numberHero
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                number,
                style = numberStyle.capFontScale(1.15f),
                color = colors.text,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                unitSymbol(state.unit),
                style = (if (compact) t.label else t.title).capFontScale(1.15f),
                color = colors.text,
                modifier = Modifier.padding(start = 5.dp).alignByBaseline(),
            )
        }
        Text(
            stringResource(R.string.home_ring_of_goal, goal),
            style = if (compact) t.bodySmall.capFontScale() else t.body,
            color = colors.text,
        )
    }
}

@Composable
internal fun CharacterHero(
    state: HomeUiState,
    tiltDegrees: () -> Float,
    onChange: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val change = stringResource(R.string.home_change)
    val friend = CompanionNames[state.character]
    val description = stringResource(
        R.string.home_companion_a11y,
        stringResource(friend.name),
        stringResource(friend.kind),
    )
    Lagoon(modifier, character = state.character) {
        Box(
            Modifier.align(Alignment.Center).fillMaxWidth(0.69f).fillMaxHeight(0.75f)
                .wateriClickable(onClickLabel = change, onClick = onChange),
            contentAlignment = Alignment.Center,
        ) {
            CompanionResponse(state.character, state.total) {
                WaterFillCharacter(
                    progress = state.progress,
                    layers = state.bands.toLayers().ifEmpty { listOf(FillLayer(WateriTheme.colors.water, 1f)) },
                    character = state.character,
                    tiltDegrees = tiltDegrees,
                    modifier = Modifier.clearAndSetSemantics { contentDescription = description },
                )
            }
        }
    }
}

@Composable
internal fun RingHero(state: HomeUiState, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val segments = state.bands.toLayers().map { RingSegment(it.color, it.fraction * state.progress) }
    Lagoon(modifier, ripples = false) {
        Box(
            Modifier.align(Alignment.Center).padding(bottom = 24.dp)
                .widthIn(max = 328.dp).fillMaxWidth(0.8f)
                .aspectRatio(1f).background(colors.card, WateriTheme.shapes.circle).padding(12.dp),
        ) {
            HydrationRing(segments, strokeWidth = 18.dp) {
                Box(Modifier.padding(horizontal = 22.dp)) { DailyAmount(state, compact = true) }
            }
        }
    }
}
