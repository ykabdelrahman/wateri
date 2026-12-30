package com.wateri.feature.widgets.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider
import com.wateri.core.model.appearance.DarkMode
import com.wateri.feature.widgets.state.WidgetPalette
import com.wateri.feature.widgets.state.WidgetTheme

/**
 * Glance colour providers for one widget theme. Following the system, every role carries its day
 * and night value so the launcher switches it live; a fixed light/dark choice uses one value.
 */
class WidgetColors(private val theme: WidgetTheme) {
    val card = role { it.card }
    val surfaceVariant = role { it.surfaceVariant }
    val text = role { it.text }
    val textMuted = role { it.textMuted }
    val primary = role { it.primary }
    val primaryContainer = role { it.primaryContainer }
    val water = role { it.water }
    val track = role { it.track }
    val success = role { it.success }

    fun dark(systemNight: Boolean) = theme.resolve(systemNight) == theme.dark

    fun cup(tint: Color): ColorProvider = role {
        lerp(Color(it.card), tint, if (it == theme.dark) 0.22f else 0.15f).toArgb()
    }

    private fun role(pick: (WidgetPalette) -> Int): ColorProvider = when (theme.darkMode) {
        DarkMode.SYSTEM -> ColorProvider(day = Color(pick(theme.light)), night = Color(pick(theme.dark)))
        DarkMode.LIGHT -> ColorProvider(Color(pick(theme.light)))
        DarkMode.DARK -> ColorProvider(Color(pick(theme.dark)))
    }
}

/** Whether [context]'s configuration is in night mode (for bitmaps, which carry one palette). */
fun Context.isNight(): Boolean =
    resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
