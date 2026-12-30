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
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit

/**
 * "Why drinks count differently": what the hydration factor is, the rule that no drink counts for more than its
 * volume, what the Beverage Hydration Index study found, and the sources. The coffee example follows [unit]
 * (250 ml, or 8 oz).
 */
@Composable
fun DrinkFactorSheet(unit: VolumeUnit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    val glass = exampleGlass(unit)
    WateriBottomSheet(onDismissRequest = onDismiss, modifier = modifier) {
        SheetHeader(stringResource(R.string.ds_factor_explainer_title), onClose = onDismiss)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Paragraph(stringResource(R.string.ds_factor_explainer_what))
            Paragraph(
                stringResource(
                    R.string.ds_factor_explainer_example,
                    VolumeFormatter.format(glass, unit, locale),
                    VolumeFormatter.format(glass * COFFEE_FACTOR, unit, locale),
                ),
            )
            Paragraph(stringResource(R.string.ds_factor_explainer_study))
            // A citation only: the study's DOI link could not be checked to open the article, so it is not tappable.
            Text(
                stringResource(
                    R.string.ds_source_byline,
                    stringResource(R.string.ds_source_maughan),
                    HydrationSources.BHI_CITATION_YEAR.toString(),
                ),
                style = WateriTheme.typography.bodySmall,
                color = WateriTheme.colors.textMuted,
            )
            Paragraph(stringResource(R.string.ds_factor_explainer_rule))
            Paragraph(stringResource(R.string.ds_factor_explainer_history))
            SourcesHeading()
        }
        SourcesList(HydrationSources.about(SourceTopic.DRINKS), Modifier.padding(horizontal = 4.dp))
    }
}

/** 250 ml, or 8 oz in either ounce. */
internal fun exampleGlass(unit: VolumeUnit): Milliliters = when (unit) {
    VolumeUnit.ML, VolumeUnit.L -> Milliliters(250.0)
    VolumeUnit.US_OZ, VolumeUnit.UK_OZ -> Milliliters.of(8.0, unit)
}

private const val COFFEE_FACTOR = 0.9
