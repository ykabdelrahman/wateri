package com.wateri.feature.settings.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/** A hydration factor as "×1.2" in the current locale's digits. */
@Composable
internal fun factorText(factor: Double): String = String.format(LocalConfiguration.current.locales[0], "×%.1f", factor)
