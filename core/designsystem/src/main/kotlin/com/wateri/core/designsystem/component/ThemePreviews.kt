package com.wateri.core.designsystem.component

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/** Light + dark preview pair used by every design-system component. */
@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFF3F7FB, widthDp = 360)
@Preview(name = "Dark", showBackground = true, backgroundColor = 0xFF0A121C, widthDp = 360, uiMode = UI_MODE_NIGHT_YES)
annotation class ThemePreviews

/** Wraps preview content in [WateriTheme] on the screen background with page gutters. */
@Composable
fun PreviewSurface(content: @Composable () -> Unit) {
    WateriTheme {
        Box(Modifier.background(WateriTheme.colors.background).padding(16.dp)) { content() }
    }
}
