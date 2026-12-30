package com.wateri.feature.settings.appearance

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.theme.WateriThemes
import com.wateri.core.designsystem.visual.FillLayer
import com.wateri.core.designsystem.visual.HydrationRing
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.RingSegment
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.appearance.ThemeId
import com.wateri.core.model.profile.Profile
import com.wateri.feature.settings.R

private const val SAMPLE = 0.6f

@Composable
internal fun ThemePreviewCard(
    themeId: ThemeId,
    darkMode: DarkMode,
    profile: Profile,
    modifier: Modifier = Modifier,
    layout: HomeLayout = HomeLayout.CHARACTER,
    colorFill: Boolean = false,
) {
    val label =
        stringResource(R.string.settings_theme_preview_a11y, stringResource(WateriThemes.accent(themeId).nameRes))
    WateriTheme(themeId = themeId, darkMode = darkMode) {
        LayoutPreview(layout, colorFill, profile, modifier.clearAndSetSemantics { contentDescription = label })
    }
}

@Composable
internal fun LayoutPreview(layout: HomeLayout, colorFill: Boolean, profile: Profile, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val sample = VolumeFormatter.format(profile.goal * SAMPLE.toDouble(), profile.volumeUnit)
    val percent = PercentFormatter.format(SAMPLE.toDouble())
    val tea = Color(0xFFE6A333)
    val juice = Color(0xFF51B880)
    val layers = if (colorFill) {
        listOf(FillLayer(colors.water, 0.6f), FillLayer(tea, 0.16f), FillLayer(juice, 0.24f))
    } else {
        listOf(FillLayer(colors.water, 1f))
    }
    WateriCard(modifier.fillMaxWidth()) {
        Crossfade(layout, animationSpec = WateriTheme.motion.standard(), label = "homeSample") { kind ->
            when (kind) {
                HomeLayout.CHARACTER -> Lagoon(
                    Modifier.fillMaxWidth().height(190.dp),
                    character = profile.characterId,
                ) {
                    WaterFillCharacter(
                        SAMPLE,
                        layers,
                        Modifier.align(Alignment.Center).width(188.dp),
                        character = profile.characterId,
                    )
                }

                HomeLayout.RING -> Lagoon(Modifier.fillMaxWidth().height(190.dp), ripples = false) {
                    Box(
                        Modifier.align(Alignment.Center).size(154.dp).background(colors.card, WateriTheme.shapes.circle)
                            .padding(8.dp),
                    ) {
                        PreviewRing(layers, percent, Modifier.size(138.dp))
                    }
                }

                HomeLayout.GRID -> Column(
                    Modifier.fillMaxWidth().height(190.dp).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        PreviewRing(layers, percent, Modifier.size(74.dp))
                        Text(sample, style = WateriTheme.typography.title, color = colors.text)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("glass" to colors.water, "tea" to tea).forEach { (key, tint) ->
                            Box(
                                Modifier.weight(1f).height(66.dp)
                                    .background(tint.copy(alpha = 0.13f), WateriTheme.shapes.medium),
                                contentAlignment = Alignment.Center,
                            ) {
                                DrinkIllustration(key, tint, Modifier.size(46.dp))
                            }
                        }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (layout == HomeLayout.GRID) percent else sample,
                style = WateriTheme.typography.numberMedium,
                color = colors.primary,
            )
            Box(Modifier.weight(1f).height(10.dp).background(colors.track, WateriTheme.shapes.pill)) {
                Box(Modifier.fillMaxWidth(SAMPLE).height(10.dp).background(colors.primary, WateriTheme.shapes.pill))
            }
            Text(
                stringResource(R.string.settings_example),
                style = WateriTheme.typography.caption,
                color = colors.textMuted,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(10.sp, 12.sp),
            )
        }
    }
}

@Composable
private fun PreviewRing(layers: List<FillLayer>, percent: String, modifier: Modifier) {
    HydrationRing(layers.map { RingSegment(it.color, it.fraction * SAMPLE) }, modifier, strokeWidth = 9.dp) {
        Text(
            percent,
            modifier = Modifier.padding(12.dp),
            style = WateriTheme.typography.title,
            maxLines = 1,
            color = WateriTheme.colors.text,
            autoSize = TextAutoSize.StepBased(10.sp, 25.sp),
        )
    }
}
