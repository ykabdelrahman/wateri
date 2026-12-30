package com.wateri.core.designsystem.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.profile.GoalBreakdown
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters

/**
 * "How your goal is calculated": the user's own numbers ([GoalBreakdownCard]), what the estimate leaves out, how it
 * compares with public guidance, a medical disclaimer and the sources. Opened from the onboarding goal step and from
 * Settings › Profile. [manualGoalMl] is the user's own goal when they set one (the breakdown is then only the
 * suggestion). [onSetOwnGoal] null hides the "Set my own goal" button.
 */
@Composable
fun GoalExplainerSheet(
    breakdown: GoalBreakdown,
    profile: Profile,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    manualGoalMl: Double? = null,
    onSetOwnGoal: (() -> Unit)? = null,
) {
    val colors = WateriTheme.colors
    val type = WateriTheme.typography
    val locale = LocalConfiguration.current.locales[0]
    WateriBottomSheet(onDismissRequest = onDismiss, modifier = modifier) {
        SheetHeader(stringResource(R.string.ds_goal_explainer_title), onClose = onDismiss)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Paragraph(stringResource(R.string.ds_goal_explainer_intro))
            GoalBreakdownCard(breakdown, profile)
            if (manualGoalMl != null) {
                val own = VolumeFormatter.format(Milliliters(manualGoalMl), profile.volumeUnit, locale)
                Paragraph(stringResource(R.string.ds_goal_explainer_manual, own))
            }
            Paragraph(stringResource(R.string.ds_goal_explainer_limits))
            Paragraph(stringResource(R.string.ds_goal_explainer_context))
            WateriCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Text(
                    stringResource(R.string.ds_goal_explainer_disclaimer_title),
                    style = type.titleSmall,
                    color = colors.text,
                    modifier = Modifier.semantics { heading() },
                )
                Text(stringResource(R.string.ds_goal_explainer_disclaimer), style = type.body, color = colors.text)
            }
            if (onSetOwnGoal != null) {
                PillButton(
                    stringResource(R.string.ds_goal_explainer_set_own),
                    onClick = onSetOwnGoal,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            SourcesHeading()
        }
        SourcesList(HydrationSources.about(SourceTopic.GOAL), Modifier.padding(horizontal = 4.dp))
    }
}

@Composable
internal fun Paragraph(text: String) {
    Text(text, style = WateriTheme.typography.body, color = WateriTheme.colors.text)
}

@Composable
internal fun SourcesHeading() {
    Text(
        stringResource(R.string.ds_sources_title),
        style = WateriTheme.typography.titleSmall,
        color = WateriTheme.colors.text,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
    )
}
