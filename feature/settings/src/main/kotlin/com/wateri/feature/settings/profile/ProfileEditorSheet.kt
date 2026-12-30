package com.wateri.feature.settings.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.icon.profileIcon
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.WeightUnit
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.AmountSheet
import com.wateri.feature.settings.component.OptionSheet
import com.wateri.feature.settings.component.SheetOption
import com.wateri.feature.settings.component.TextEntrySheet
import com.wateri.feature.settings.component.VolumeEntry

/** Profile events; [from] binds them to a [ProfileViewModel]. */
internal data class ProfileActions(
    val onName: (String) -> Unit = {},
    val onGender: (Gender) -> Unit = {},
    val onWeight: (Double, WeightUnit) -> Unit = { _, _ -> },
    val onActivity: (ActivityLevel) -> Unit = {},
    val onClimate: (Climate) -> Unit = {},
    val onGoal: (Milliliters) -> Unit = {},
    val onUseSuggested: () -> Unit = {},
) {
    companion object {
        fun from(vm: ProfileViewModel) = ProfileActions(
            onName = vm::setName,
            onGender = vm::setGender,
            onWeight = vm::setWeight,
            onActivity = vm::setActivity,
            onClimate = vm::setClimate,
            onGoal = vm::setManualGoal,
            onUseSuggested = vm::useSuggestedGoal,
        )
    }
}

/** The sheet for one [ProfileEditor]. */
@Composable
internal fun ProfileEditorSheet(
    editor: ProfileEditor,
    profile: Profile,
    actions: ProfileActions,
    onDismiss: () -> Unit,
) {
    when (editor) {
        ProfileEditor.NAME -> TextEntrySheet(
            title = stringResource(R.string.settings_name_title),
            initial = profile.name,
            placeholder = stringResource(R.string.settings_name_placeholder),
            maxLength = ProfileViewModel.MAX_NAME,
            onConfirm = {
                actions.onName(it)
                onDismiss()
            },
            onDismiss = onDismiss,
        )

        ProfileEditor.GENDER -> OptionSheet(
            title = stringResource(R.string.settings_gender),
            options = Gender.entries.map {
                val art = profileIcon(it)
                SheetOption(it, stringResource(ProfileLabels.gender(it)), icon = art.drawable, iconColor = art.tint)
            },
            selected = profile.gender,
            onSelect = actions.onGender,
            onDismiss = onDismiss,
        )

        ProfileEditor.WEIGHT -> WeightSheet(profile.weightKg, profile.weightUnit, { kg, unit ->
            actions.onWeight(kg, unit)
            onDismiss()
        }, onDismiss)

        ProfileEditor.ACTIVITY -> OptionSheet(
            title = stringResource(R.string.settings_activity),
            options = ActivityLevel.entries.map {
                val art = profileIcon(it)
                SheetOption(
                    it,
                    stringResource(ProfileLabels.activity(it)),
                    stringResource(ProfileLabels.activityDescription(it)),
                    art.drawable,
                    art.tint,
                )
            },
            selected = profile.activityLevel,
            onSelect = actions.onActivity,
            onDismiss = onDismiss,
        )

        ProfileEditor.CLIMATE -> OptionSheet(
            title = stringResource(R.string.settings_climate),
            options = Climate.entries.map {
                val art = profileIcon(it)
                SheetOption(
                    it,
                    stringResource(ProfileLabels.climate(it)),
                    stringResource(ProfileLabels.climateDescription(it)),
                    art.drawable,
                    art.tint,
                )
            },
            selected = profile.climate,
            onSelect = actions.onClimate,
            onDismiss = onDismiss,
        )

        ProfileEditor.GOAL -> {
            val pad = VolumeEntry.padUnit(profile.volumeUnit)
            val range = ProfileViewModel.GOAL_RANGE_ML
            AmountSheet(
                title = stringResource(R.string.settings_goal_title),
                unitLabel = unitSymbol(pad),
                initialDigits = VolumeEntry.digitsFor(profile.goal, pad),
                maxDigits = VolumeEntry.maxDigits(pad),
                note = stringResource(
                    R.string.settings_goal_sheet_note,
                    VolumeFormatter.format(Milliliters(range.start), profile.volumeUnit),
                    VolumeFormatter.format(Milliliters(range.endInclusive), profile.volumeUnit),
                ),
                isValid = { VolumeEntry.toMilliliters(it, pad).value in range },
                onConfirm = {
                    actions.onGoal(VolumeEntry.toMilliliters(it, pad))
                    onDismiss()
                },
                onDismiss = onDismiss,
            )
        }
    }
}
