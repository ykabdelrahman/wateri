package com.wateri.feature.settings.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics

/**
 * Hides purely decorative [content] from screen readers. `WaterFillCharacter` always announces a
 * hydration percentage, which is wrong for the settings previews (they show a fixed sample fill).
 */
@Composable
internal fun Decorative(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.clearAndSetSemantics {}, contentAlignment = Alignment.Center) { content() }
}
