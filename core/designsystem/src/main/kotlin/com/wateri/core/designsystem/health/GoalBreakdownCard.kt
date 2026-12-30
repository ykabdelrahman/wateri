package com.wateri.core.designsystem.health

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.common.format.WeightFormatter
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.GoalBreakdown
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import kotlin.math.abs

/**
 * The user's own numbers, one line per input, each rounded to 10 ml; a rounding line (when needed) makes the shown
 * lines add up to the suggested goal exactly. Lines that add nothing (temperate climate, not pregnant…) are left out,
 * except activity, which shows +0 for sedentary so the user sees it was taken into account.
 */
@Composable
internal fun GoalBreakdownCard(breakdown: GoalBreakdown, profile: Profile, modifier: Modifier = Modifier) {
    val lines = breakdown.displayLines()
    val locale = LocalConfiguration.current.locales[0]
    val unit = profile.volumeUnit
    val weight = WeightFormatter.format(profile.weightKg, profile.weightUnit, locale)
    WateriCard(modifier.fillMaxWidth()) {
        Line(stringResource(R.string.ds_goal_line_baseline), amount(lines.baselineMl, unit, signed = false))
        SettingsDivider()
        Line(stringResource(R.string.ds_goal_line_weight, weight), amount(lines.weightMl, unit))
        SettingsDivider()
        Line(
            stringResource(R.string.ds_goal_line_activity, stringResource(activityLabel(profile.activityLevel))),
            amount(lines.activityMl, unit),
        )
        if (profile.gender == Gender.MALE) {
            SettingsDivider()
            Line(stringResource(R.string.ds_goal_line_sex_male), amount(lines.sexMl, unit))
        }
        if (lines.pregnancyMl != 0.0) {
            SettingsDivider()
            val label = if (profile.gender == Gender.BREASTFEEDING) {
                R.string.ds_goal_line_breastfeeding
            } else {
                R.string.ds_goal_line_pregnancy
            }
            Line(stringResource(label), amount(lines.pregnancyMl, unit))
        }
        if (profile.climate != Climate.TEMPERATE) {
            SettingsDivider()
            val climate = stringResource(
                if (profile.climate == Climate.HOT) R.string.ds_climate_hot else R.string.ds_climate_cold,
            )
            Line(stringResource(R.string.ds_goal_line_climate, climate), amount(lines.climateMl, unit))
        }
        if (abs(lines.roundingMl) >= HALF_ML) {
            SettingsDivider()
            Line(stringResource(R.string.ds_goal_line_rounding), amount(lines.roundingMl, unit))
        }
        SettingsDivider()
        Line(
            stringResource(R.string.ds_goal_line_total),
            amount(lines.totalMl, unit, signed = false),
            style = WateriTheme.typography.titleSmall,
        )
    }
}

/** "+140 ml", "−10 ml", or "1,780 ml" when not [signed], in the profile's unit. */
@Composable
private fun amount(ml: Double, unit: VolumeUnit, signed: Boolean = true): String {
    val text = VolumeFormatter.format(Milliliters(abs(ml)), unit, LocalConfiguration.current.locales[0])
    return when {
        !signed -> text
        ml < -HALF_ML -> stringResource(R.string.ds_goal_minus, text)
        else -> stringResource(R.string.ds_goal_plus, text)
    }
}

/** One line: label and amount side by side, the amount under the label from font size 1.3; one spoken node. */
@Composable
private fun Line(label: String, value: String, style: TextStyle = WateriTheme.typography.body) {
    val colors = WateriTheme.colors
    val stacked = LocalDensity.current.fontScale > STACK_FONT_SCALE
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = style, color = colors.text)
            if (stacked) Text(value, style = style, color = colors.textMuted)
        }
        if (!stacked) {
            Spacer(Modifier.width(12.dp))
            Text(value, style = style, color = colors.text)
        }
    }
}

internal fun activityLabel(level: ActivityLevel): Int = when (level) {
    ActivityLevel.SEDENTARY -> R.string.ds_activity_sedentary
    ActivityLevel.LIGHT -> R.string.ds_activity_light
    ActivityLevel.MODERATE -> R.string.ds_activity_moderate
    ActivityLevel.VERY_ACTIVE -> R.string.ds_activity_very
}

private const val HALF_ML = 0.5
private const val STACK_FONT_SCALE = 1.25f
