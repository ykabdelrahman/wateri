package com.wateri.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Primary call to action ("Continue", "Add", "Save"): bevelled action, 56 dp tall.
 * One per screen. [loading] keeps the width and swaps the label for a spinner.
 */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: Int? = null,
) {
    val colors = WateriTheme.colors
    val loadingLabel = stringResource(R.string.ds_loading)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 168.dp, minHeight = 56.dp)
            .alpha(if (enabled) 1f else 0.48f)
            .wateriClickable(enabled = enabled && !loading, onClick = onClick)
            .clip(WateriTheme.shapes.large)
            .background(colors.primaryGradientEnd)
            .padding(bottom = 3.dp)
            .clip(WateriTheme.shapes.large)
            .background(colors.primaryGradientStart)
            .semantics { if (loading) stateDescription = loadingLabel }
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(if (loading) 0f else 1f),
        ) {
            if (leadingIcon != null) {
                Icon(painterResource(leadingIcon), null, Modifier.size(22.dp), tint = colors.onGradient)
                Spacer(Modifier.width(8.dp))
            }
            ButtonLabel(text, colors.onGradient, WateriTheme.typography.pillLabel, maxLines = 2)
        }
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = colors.onGradient, strokeWidth = 2.dp)
        }
    }
}

/**
 * Button text breaks only between words: one line by default, [maxLines] = 2 with centred text for labels
 * like "Battery settings" at large text, ellipsis as a last resort. Several buttons side by side belong
 * in a `FlowRow` (or each gets `Modifier.weight`), so a narrow screen wraps buttons, not letters.
 */
@Composable
private fun ButtonLabel(
    text: String,
    color: Color,
    style: TextStyle = WateriTheme.typography.label,
    maxLines: Int = 1,
) {
    Text(
        text,
        style = style,
        color = color,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        textAlign = TextAlign.Center,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * Secondary action next to or under a [PillButton] ("Change unit", "Skip"): tinted pill, primary text.
 * Set [quiet] for a text-only variant without the container.
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    quiet: Boolean = false,
    destructive: Boolean = false,
) {
    val colors = WateriTheme.colors
    val content = if (destructive) colors.danger else colors.primary
    val fill = if (destructive) colors.danger.copy(alpha = 0.1f) else colors.primaryContainer
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(WateriTheme.shapes.pill)
            .then(if (quiet) Modifier else Modifier.background(fill))
            .wateriClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        ButtonLabel(text, content, maxLines = 2)
    }
}

@Preview(name = "Narrow light", widthDp = 320, showBackground = true, backgroundColor = 0xFFF3F7FB)
@Preview(
    name = "Narrow dark",
    widthDp = 320,
    showBackground = true,
    backgroundColor = 0xFF0A121C,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun NarrowButtonsPreview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton("Continue", onClick = {}, modifier = Modifier.fillMaxWidth())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton("Change unit", onClick = {})
            SecondaryButton("Skip", onClick = {}, quiet = true)
            SecondaryButton("Delete", onClick = {}, quiet = true, destructive = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton("Change unit of measurement", onClick = {}, modifier = Modifier.weight(1f))
            PillButton("Save", onClick = {}, modifier = Modifier.weight(1f))
        }
    }
}
