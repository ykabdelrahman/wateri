package com.wateri.feature.settings.general

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.theme.WateriTypography
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.CheckRow
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import java.util.Locale

/**
 * App language: System default plus every tag in `settings_language_tags`, each named in its own language
 * ("English", "العربية"). Picking one recreates the activity in that language.
 */
@Composable
internal fun LanguageContent(onBack: () -> Unit) {
    val context = LocalContext.current
    val selected = AppLocales.selectedLanguage(context)
    val options = listOf(null) + stringArrayResource(R.array.settings_language_tags)
    SettingsScaffold(stringResource(R.string.settings_language), onBack) {
        SettingsGroup(title = null, footer = stringResource(R.string.settings_language_footer)) {
            DividedRows(options) { tag ->
                CheckRow(
                    title = tag?.let(LanguageNames::native) ?: stringResource(R.string.settings_language_system),
                    checked = tag == selected,
                    leadingIcon = if (tag == null) R.drawable.settings_ic_globe else null,
                    leading = tag?.let { { LanguageSample(it) } },
                    onClick = { if (tag != selected) AppLocales.select(context, tag) },
                )
            }
        }
    }
}

@Composable
private fun LanguageSample(tag: String) {
    val colors = WateriTheme.colors
    Box(
        Modifier.size(36.dp)
            .background(colors.primary.copy(alpha = 0.11f), WateriTheme.shapes.small)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (tag == "ar") "أ" else "Aa",
            style = WateriTypography.forLanguage(tag).titleSmall,
            color = colors.primary,
        )
    }
}

internal object LanguageNames {
    /** "العربية" for "ar": the language named in itself, so anyone can find their own. */
    fun native(tag: String): String {
        val locale = Locale.forLanguageTag(tag)
        return locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
    }

    /** The settings home value: the chosen language, or null when the app follows the system. */
    fun current(context: Context): String? = AppLocales.selectedLanguage(context)?.let(::native)
}
