package com.wateri.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.ThemeId

/**
 * Root theme. Resolves [darkMode] against the system, picks the accent for [themeId], and also feeds
 * a matching Material 3 scheme so stock components (Switch, text fields, ripples) stay on-brand.
 */
@Composable
fun WateriTheme(
    themeId: ThemeId = ThemeId.DEFAULT,
    darkMode: DarkMode = DarkMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (darkMode) {
        DarkMode.SYSTEM -> isSystemInDarkTheme()
        DarkMode.LIGHT -> false
        DarkMode.DARK -> true
    }
    val colors = remember(themeId, dark) { WateriThemes.colors(WateriThemes.accent(themeId), dark) }
    val reduced = rememberReducedMotion()
    val motion = remember(reduced) { WateriMotion(reduced = reduced) }
    val typography = wateriTypographyForLocale()
    CompositionLocalProvider(
        LocalWateriColors provides colors,
        LocalWateriTypography provides typography,
        LocalWateriShapes provides WateriShapes(),
        LocalWateriSpacing provides WateriSpacing(),
        LocalWateriMotion provides motion,
    ) {
        MaterialTheme(
            colorScheme = remember(colors) { colors.toMaterial() },
            typography = remember(typography) { typography.toMaterial() },
        ) {
            CompositionLocalProvider(LocalTextStyle provides typography.body, content = content)
        }
    }
}

/** Token accessors: `WateriTheme.colors.primary`, `WateriTheme.typography.title`, … */
object WateriTheme {
    val colors: WateriColors
        @Composable @ReadOnlyComposable
        get() = LocalWateriColors.current
    val typography: WateriTypography
        @Composable @ReadOnlyComposable
        get() = LocalWateriTypography.current
    val shapes: WateriShapes
        @Composable @ReadOnlyComposable
        get() = LocalWateriShapes.current
    val spacing: WateriSpacing
        @Composable @ReadOnlyComposable
        get() = LocalWateriSpacing.current
    val motion: WateriMotion
        @Composable @ReadOnlyComposable
        get() = LocalWateriMotion.current
}

private fun WateriColors.toMaterial(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = text,
        secondary = primary,
        onSecondary = onPrimary,
        background = background,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = textMuted,
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = card,
        outline = outline,
        outlineVariant = divider,
        error = danger,
        scrim = scrim,
    )
}
