package com.wateri.feature.settings.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.common.format.WeightFormatter
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.health.GoalExplainerSheet
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.CompanionNames
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.Decorative
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold

/** Which profile editor is open. */
internal enum class ProfileEditor { NAME, GENDER, WEIGHT, ACTIVITY, CLIMATE, GOAL }

/** Profile: body inputs, the goal (suggested or manual), the character and the estimate note. */
@Composable
internal fun ProfileContent(
    state: ProfileUiState,
    actions: ProfileActions,
    onOpenCharacters: () -> Unit,
    onBack: () -> Unit,
) {
    var editor by rememberSaveable { mutableStateOf<ProfileEditor?>(null) }
    var explainer by rememberSaveable { mutableStateOf(false) }
    val profile = state.profile
    SettingsScaffold(stringResource(R.string.settings_section_profile), onBack) {
        CharacterCard(state, onOpenCharacters)
        SettingsGroup(title = stringResource(R.string.settings_personal)) {
            SettingsRow(
                stringResource(R.string.settings_name),
                value = profile.name.ifBlank { stringResource(R.string.settings_name_empty) },
                onClick = { editor = ProfileEditor.NAME },
            )
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_gender),
                value = stringResource(ProfileLabels.gender(profile.gender)),
                onClick = { editor = ProfileEditor.GENDER },
            )
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_weight),
                value = WeightFormatter.format(profile.weightKg, profile.weightUnit),
                onClick = { editor = ProfileEditor.WEIGHT },
            )
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_activity),
                value = stringResource(ProfileLabels.activity(profile.activityLevel)),
                onClick = { editor = ProfileEditor.ACTIVITY },
            )
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_climate),
                value = stringResource(ProfileLabels.climate(profile.climate)),
                onClick = { editor = ProfileEditor.CLIMATE },
            )
        }
        GoalGroup(
            state,
            onEdit = { editor = ProfileEditor.GOAL },
            onExplain = { explainer = true },
            onUseSuggested = actions.onUseSuggested,
        )
        Text(
            stringResource(R.string.settings_goal_note),
            style = WateriTheme.typography.bodySmall,
            color = WateriTheme.colors.textMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
    editor?.let { ProfileEditorSheet(it, profile, actions, onDismiss = { editor = null }) }
    if (explainer) {
        GoalExplainerSheet(
            breakdown = state.goalBreakdown,
            profile = profile,
            onDismiss = { explainer = false },
            manualGoalMl = profile.goal.value.takeIf { profile.goalIsManual },
            onSetOwnGoal = {
                explainer = false
                editor = ProfileEditor.GOAL
            },
        )
    }
}

@Composable
private fun GoalGroup(state: ProfileUiState, onEdit: () -> Unit, onExplain: () -> Unit, onUseSuggested: () -> Unit) {
    val colors = WateriTheme.colors
    val profile = state.profile
    SettingsGroup(
        stringResource(R.string.settings_goal_title),
        subtitle = stringResource(
            if (profile.goalIsManual) R.string.settings_goal_manual_sub else R.string.settings_goal_auto_sub,
        ),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DrinkIllustration("bottle", colors.water, Modifier.size(48.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                VolumeFormatter.format(profile.goal, profile.volumeUnit),
                style = WateriTheme.typography.title,
                color = colors.text,
                modifier = Modifier.weight(1f),
            )
        }
        SettingsDivider()
        SettingsRow(stringResource(R.string.settings_goal_how), onClick = onExplain)
        SettingsDivider()
        SettingsRow(stringResource(R.string.settings_goal_set), titleColor = colors.primary, onClick = onEdit)
        if (profile.goalIsManual) {
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_goal_use_suggested),
                value = VolumeFormatter.format(state.suggestedGoal, profile.volumeUnit),
                onClick = onUseSuggested,
            )
        }
    }
}

@Composable
private fun CharacterCard(state: ProfileUiState, onClick: () -> Unit) {
    val colors = WateriTheme.colors
    val info = CompanionNames[state.profile.characterId]
    WateriCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Lagoon(Modifier.fillMaxWidth().height(156.dp), character = state.profile.characterId) {
            Decorative(Modifier.align(Alignment.Center)) {
                WaterFillCharacter(
                    progress = 0f,
                    layers = emptyList(),
                    character = state.profile.characterId,
                    modifier = Modifier.width(164.dp),
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.settings_friend_name, stringResource(info.name), stringResource(info.kind)),
                    style = WateriTheme.typography.titleSmall,
                    color = colors.text,
                )
                Text(
                    stringResource(R.string.settings_character_sub),
                    style = WateriTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
            Icon(painterResource(WateriIcons.Ui.chevronRight), null, Modifier.size(20.dp), tint = colors.primary)
        }
    }
}
