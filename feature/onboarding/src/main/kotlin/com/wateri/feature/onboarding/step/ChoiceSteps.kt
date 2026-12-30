package com.wateri.feature.onboarding.step

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.SelectableOptionCard
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.icon.ProfileIcon
import com.wateri.core.designsystem.icon.profileIcon
import com.wateri.core.designsystem.visual.ClimateScene
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.feature.onboarding.R

/** One selectable answer: title, optional description and icon. */
internal data class Choice<T>(val value: T, @StringRes val title: Int, @StringRes val body: Int? = null)

private val genders = listOf(
    Choice(Gender.MALE, R.string.gender_male),
    Choice(Gender.FEMALE, R.string.gender_female),
    Choice(Gender.PREGNANT, R.string.gender_pregnant),
    Choice(Gender.BREASTFEEDING, R.string.gender_breastfeeding),
    Choice(Gender.OTHER, R.string.gender_other),
)

private val activities = listOf(
    Choice(
        ActivityLevel.SEDENTARY,
        R.string.activity_sedentary,
        R.string.activity_sedentary_desc,
    ),
    Choice(ActivityLevel.LIGHT, R.string.activity_light, R.string.activity_light_desc),
    Choice(
        ActivityLevel.MODERATE,
        R.string.activity_moderate,
        R.string.activity_moderate_desc,
    ),
    Choice(ActivityLevel.VERY_ACTIVE, R.string.activity_very, R.string.activity_very_desc),
)

private val climates = listOf(
    Choice(Climate.HOT, R.string.climate_hot),
    Choice(Climate.TEMPERATE, R.string.climate_temperate),
    Choice(Climate.COLD, R.string.climate_cold),
)

@Composable
internal fun GenderStep(selected: Gender?, onSelect: (Gender) -> Unit, modifier: Modifier = Modifier) = ChoiceStep(
    R.string.onboarding_gender_title,
    R.string.onboarding_gender_body,
    genders,
    ::profileIcon,
    selected,
    onSelect,
    modifier,
)

@Composable
internal fun ActivityStep(selected: ActivityLevel?, onSelect: (ActivityLevel) -> Unit, modifier: Modifier = Modifier) =
    ChoiceStep(
        R.string.onboarding_activity_title,
        R.string.onboarding_activity_body,
        activities,
        ::profileIcon,
        selected,
        onSelect,
        modifier,
    )

@Composable
internal fun ClimateStep(selected: Climate, onSelect: (Climate) -> Unit, modifier: Modifier = Modifier) = ChoiceStep(
    R.string.onboarding_climate_title,
    R.string.onboarding_climate_body,
    climates,
    ::profileIcon,
    selected,
    onSelect,
    modifier,
)

@Composable
private fun <T> ChoiceStep(
    @StringRes title: Int,
    @StringRes body: Int,
    choices: List<Choice<T>>,
    icon: (T) -> ProfileIcon,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier,
) {
    Column(modifier.verticalScroll(rememberScrollState())) {
        StepHeader(stringResource(title), stringResource(body))
        if (selected is Climate) {
            ClimateScene(selected, Modifier.padding(horizontal = 20.dp, vertical = 4.dp).fillMaxWidth())
        }
        Column(
            Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            choices.forEach { choice ->
                val art = icon(choice.value)
                SelectableOptionCard(
                    title = stringResource(choice.title),
                    selected = choice.value == selected,
                    onClick = { onSelect(choice.value) },
                    subtitle = choice.body?.let { stringResource(it) },
                    icon = art.drawable,
                    iconColor = art.tint,
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ActivityStepPreview() = PreviewSurface { ActivityStep(ActivityLevel.LIGHT, {}) }

@ThemePreviews
@Composable
private fun GenderStepPreview() = PreviewSurface { GenderStep(Gender.FEMALE, {}) }
