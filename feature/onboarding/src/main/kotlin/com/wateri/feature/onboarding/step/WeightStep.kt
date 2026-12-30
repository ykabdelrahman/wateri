package com.wateri.feature.onboarding.step

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.component.WeightPicker
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.WeightUnit
import com.wateri.feature.onboarding.OnboardingViewModel
import com.wateri.feature.onboarding.R

/** kg / lb tabs, a live "75.4 kg" readout and the snapping ruler. Weight is always stored in kg. */
@Composable
internal fun WeightStep(
    weightKg: Double,
    unit: WeightUnit,
    onWeightChange: (Double) -> Unit,
    onUnitChange: (WeightUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    Column(modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        StepHeader(stringResource(R.string.onboarding_weight_title), stringResource(R.string.onboarding_weight_body))
        WateriCard(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WeightPicker(
                    weightKg = weightKg,
                    unit = unit,
                    rangeKg = OnboardingViewModel.MIN_KG..OnboardingViewModel.MAX_KG,
                    onWeightChange = onWeightChange,
                    onUnitChange = onUnitChange,
                )
                Text(
                    stringResource(R.string.onboarding_weight_hint),
                    style = WateriTheme.typography.bodySmall,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun WeightStepPreview() = PreviewSurface { WeightStep(75.0, WeightUnit.KG, {}, {}) }
