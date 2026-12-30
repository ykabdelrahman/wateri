package com.wateri.feature.settings.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.EmptyState
import com.wateri.core.designsystem.component.SearchField
import com.wateri.core.designsystem.component.TabLayout
import com.wateri.core.designsystem.component.WateriTimePicker
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.ConfirmDialog
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.navigation.ProfileRoute

/** Stateless settings home: title, search, profile card and every group, filtered by the query. */
@Composable
internal fun SettingsHomeContent(
    state: SettingsHomeUiState,
    env: SettingsEnvironment,
    actions: SettingsHomeActions,
    modifier: Modifier = Modifier,
) {
    val titles = SettingsEntry.entries.associateWith { stringResource(it.title) }
    val visible = SettingsSearch.filter(state.query) { titles.getValue(it) }
    val profileTitle = stringResource(R.string.settings_section_profile)
    val showProfile = SettingsSearch.showsProfile(state.query, profileTitle, state.profile.name)
    var pickDayStart by remember { mutableStateOf(false) }
    var resetStep by remember { mutableIntStateOf(0) }
    val scroll = rememberScrollState()
    LaunchedEffect(state.query) {
        if (state.query.isNotBlank()) scroll.scrollTo(0)
    }
    val profile: @Composable () -> Unit = {
        if (showProfile) {
            ProfileCard(
                state.profile,
                onClick = { actions.onNavigate(ProfileRoute) },
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
    val gutter = WateriTheme.spacing.screen
    TabLayout(
        modifier.imePadding(),
        columnWidth = 640.dp,
        controls = { wide ->
            Column(Modifier.padding(horizontal = gutter)) {
                Text(
                    stringResource(R.string.settings_title),
                    style = WateriTheme.typography.headline,
                    color = WateriTheme.colors.text,
                    modifier = Modifier.padding(vertical = 14.dp).semantics { heading() },
                )
                SearchField(
                    query = state.query,
                    onQueryChange = actions.onQueryChange,
                    placeholder = stringResource(R.string.settings_search),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (wide) profile()
            }
        },
    ) { wide ->
        Column(Modifier.fillMaxWidth().padding(horizontal = gutter).verticalScroll(scroll)) {
            if (!wide) profile()
            SettingsSection.entries.forEach { section ->
                val rows = visible.filter { it.section == section }
                if (rows.isNotEmpty()) {
                    SettingsGroup(
                        title = stringResource(section.title),
                        subtitle = section.subtitle?.let { stringResource(it) },
                    ) {
                        DividedRows(rows, inset = true) { entry ->
                            SettingsEntryRow(entry, state, env, actions, { pickDayStart = true }, { resetStep = 1 })
                        }
                    }
                }
            }
            if (visible.isEmpty() && !showProfile) {
                EmptyState(
                    title = stringResource(R.string.settings_search_empty_title),
                    message = stringResource(R.string.settings_search_empty_body, state.query.trim()),
                    modifier = Modifier.padding(top = 32.dp),
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
    if (pickDayStart) {
        WateriTimePicker(state.profile.dayStartAt, onPick = actions.onDayStart, onDismiss = { pickDayStart = false })
    }
    ResetDialogs(resetStep, onStep = { resetStep = it }, onConfirmed = actions.onResetConfirmed)
}

/** Reset needs two confirmations: what goes, then "this can't be undone". */
@Composable
private fun ResetDialogs(step: Int, onStep: (Int) -> Unit, onConfirmed: () -> Unit) {
    when (step) {
        1 -> ConfirmDialog(
            title = stringResource(R.string.settings_reset_title),
            message = stringResource(R.string.settings_reset_body),
            confirmLabel = stringResource(R.string.settings_continue),
            onConfirm = { onStep(2) },
            onDismiss = { onStep(0) },
            destructive = true,
        )

        2 -> ConfirmDialog(
            title = stringResource(R.string.settings_reset_title_2),
            message = stringResource(R.string.settings_reset_body_2),
            confirmLabel = stringResource(R.string.settings_reset_confirm),
            onConfirm = {
                onStep(0)
                onConfirmed()
            },
            onDismiss = { onStep(0) },
            destructive = true,
        )
    }
}
