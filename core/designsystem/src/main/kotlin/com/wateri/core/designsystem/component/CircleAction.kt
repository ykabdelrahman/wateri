package com.wateri.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/** A compact navigation control with a 48 dp touch target, including the rim. */
@Composable
fun CircleAction(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = WateriTheme.colors.text,
    background: Color = WateriTheme.colors.card,
) {
    val shape = WateriTheme.shapes.circle
    Box(
        modifier
            .size(48.dp)
            .wateriClickable(onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(3.dp)
            .background(background, shape)
            .border(1.dp, WateriTheme.colors.divider, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), null, Modifier.size(22.dp), tint = tint)
    }
}
