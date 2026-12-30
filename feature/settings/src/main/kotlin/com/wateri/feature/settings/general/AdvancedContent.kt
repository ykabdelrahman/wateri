package com.wateri.feature.settings.general

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import com.wateri.feature.settings.diagnostics.DiagnosticsSection
import com.wateri.feature.settings.reminders.RemindersViewModel

/**
 * Advanced: re-arm every alarm on demand, the local diagnostics log, and (debug builds only, when
 * [onOpenDesignGallery] is not null) the design gallery.
 */
@Composable
internal fun AdvancedScreen(
    onOpenDesignGallery: (() -> Unit)?,
    onBack: () -> Unit,
    reminders: RemindersViewModel = hiltViewModel(),
) {
    var message by remember { mutableStateOf<String?>(null) }
    var rearming by remember { mutableStateOf(false) }
    val rearmed = stringResource(R.string.settings_rearmed)
    val rearmFailed = stringResource(R.string.settings_rearm_failed)
    SettingsScaffold(
        stringResource(R.string.settings_advanced),
        onBack,
        message = message,
        onMessageShown = { message = null },
    ) {
        SettingsGroup(title = null, footer = stringResource(R.string.settings_rearm_footer)) {
            // The confirmation waits for the reschedule to finish; taps while it runs are ignored.
            SettingsRow(
                stringResource(if (rearming) R.string.settings_rearming else R.string.settings_rearm),
                leadingIcon = R.drawable.settings_ic_bell,
                onClick = {
                    if (!rearming) {
                        rearming = true
                        reminders.rescheduleNow { ok ->
                            rearming = false
                            message = if (ok) rearmed else rearmFailed
                        }
                    }
                },
            )
        }
        DiagnosticsSection()
        if (onOpenDesignGallery != null) {
            SettingsGroup(stringResource(R.string.settings_for_the_curious)) {
                SettingsRow(
                    stringResource(R.string.settings_design_gallery),
                    subtitle = stringResource(R.string.settings_design_gallery_sub),
                    leadingIcon = R.drawable.settings_ic_palette,
                    onClick = onOpenDesignGallery,
                )
            }
        }
    }
}
