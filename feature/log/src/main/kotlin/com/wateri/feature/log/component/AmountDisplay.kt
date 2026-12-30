package com.wateri.feature.log.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.icon.DrinkIllustration
import com.wateri.core.designsystem.text.drinkName
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.theme.capFontScale
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.log.R

/** The quiet second line has a reserved height so the number pad never jumps on a drink change. */
@Composable
internal fun AmountDisplay(
    digits: String,
    unit: VolumeUnit,
    drink: DrinkType?,
    modifier: Modifier = Modifier,
    counted: Milliliters? = null,
    compact: Boolean = false,
) {
    val colors = WateriTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    val amount = digits.ifEmpty { "0" }
    val name = drinkName(drink?.name.orEmpty())
    val countedText = counted?.let {
        // Keep the credited amount and its unit together across line breaks.
        val volume = VolumeFormatter.format(it, unit, locale).replace(' ', '\u00a0')
        stringResource(R.string.log_counts_as, volume)
    }
    val amountText = stringResource(R.string.log_amount_a11y, "$amount ${unitSymbol(unit)}", name)
    val spoken = if (countedText == null) amountText else "$amountText. $countedText"
    Row(
        modifier.clearAndSetSemantics {
            contentDescription = spoken.replace('\u00a0', ' ')
            liveRegion = LiveRegionMode.Polite
        }.background(colors.card, WateriTheme.shapes.large)
            .border(1.dp, colors.divider, WateriTheme.shapes.large)
            .padding(horizontal = 20.dp, vertical = if (compact) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // At large text sizes, let the credit use the space of the repeated cup illustration.
        if (drink != null && (!compact || LocalDensity.current.fontScale <= 1.3f)) {
            val color = DrinkPalette.parseHex(drink.colorHex, colors.water)
            DrinkIllustration(
                drink.icon,
                color,
                Modifier.size(
                    if (compact) 56.dp else 76.dp,
                ).background(color.copy(alpha = 0.16f), WateriTheme.shapes.circle).padding(9.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                if (compact && countedText != null) "$name · $countedText" else name,
                style = if (compact) WateriTheme.typography.labelSmall else WateriTheme.typography.label,
                color = colors.primary,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    amount,
                    modifier = Modifier.weight(1f, fill = false),
                    style = WateriTheme.typography.numberHero.capFontScale(),
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = if (compact) 34.sp else 50.sp),
                    color = if (digits.isEmpty()) colors.textSubtle else colors.text,
                )
                Text(
                    unitSymbol(unit),
                    style = WateriTheme.typography.titleSmall,
                    color = colors.textMuted,
                    modifier = Modifier.padding(top = if (compact) 4.dp else 12.dp),
                )
            }
            if (!compact) {
                Text(
                    countedText ?: " ",
                    style = WateriTheme.typography.bodySmall,
                    color = colors.textMuted,
                    modifier = Modifier.alpha(if (countedText == null) 0f else 1f),
                )
            }
        }
    }
}
