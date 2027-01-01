package com.wateri.feature.settings.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.health.HydrationSources
import com.wateri.core.designsystem.health.SourcesList
import com.wateri.core.designsystem.health.openLink
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.WateriMark
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold

/**
 * About: version, the "made free" promise, in-app updates, the privacy policy / terms / support (each opens the
 * matching page on wateri.vercel.app in the browser, Arabic on the `/ar/…` page), the scientific sources behind the
 * goal and the drink factors, and the licences of everything bundled.
 */
@Composable
internal fun AboutScreen(onOpenUpdates: (() -> Unit)?, onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember { appVersionLabel(context) }
    val language = remember { AppLocales.locale(context).language }
    val colors = WateriTheme.colors
    SettingsScaffold(stringResource(R.string.settings_about), onBack) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            WateriMark(Modifier.padding(top = 8.dp).width(104.dp))
            Text(
                stringResource(R.string.settings_about_name),
                style = WateriTheme.typography.headline,
                color = colors.text,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                stringResource(R.string.settings_about_version, version),
                style = WateriTheme.typography.bodySmall,
                color = colors.textMuted,
            )
        }
        SettingsGroup(stringResource(R.string.settings_made_free)) {
            Text(
                stringResource(R.string.settings_made_free_body),
                style = WateriTheme.typography.body,
                color = colors.text,
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(16.dp),
            )
        }
        if (onOpenUpdates != null) {
            SettingsGroup(title = null) {
                SettingsRow(
                    stringResource(R.string.settings_updates),
                    leadingIcon = R.drawable.settings_ic_update,
                    onClick = onOpenUpdates,
                )
            }
        }
        SettingsGroup(stringResource(R.string.settings_legal)) {
            val legal = listOf(
                Triple(R.string.settings_privacy_policy, R.drawable.settings_ic_shield, AboutLinks.privacy(language)),
                Triple(R.string.settings_terms, R.drawable.settings_ic_document, AboutLinks.terms(language)),
                Triple(R.string.settings_support, R.drawable.settings_ic_message, AboutLinks.support(language)),
            )
            DividedRows(legal, inset = true) { (title, icon, url) ->
                SettingsRow(stringResource(title), leadingIcon = icon, onClick = { context.openLink(url) })
            }
        }
        SettingsGroup(stringResource(R.string.settings_sources)) {
            SourcesList(HydrationSources.all)
        }
        SettingsGroup(stringResource(R.string.settings_licences)) {
            DividedRows(LICENCES) { (title, body) ->
                SettingsRow(stringResource(title), subtitle = stringResource(body))
            }
        }
    }
}

private val LICENCES = listOf(
    R.string.settings_licence_font to R.string.settings_licence_font_body,
    R.string.settings_licence_font_arabic to R.string.settings_licence_font_arabic_body,
    R.string.settings_licence_art to R.string.settings_licence_art_body,
    R.string.settings_licence_libraries to R.string.settings_licence_libraries_body,
)
