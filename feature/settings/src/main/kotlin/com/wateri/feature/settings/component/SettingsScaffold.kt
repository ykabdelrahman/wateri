package com.wateri.feature.settings.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.designsystem.component.CircleAction
import com.wateri.core.designsystem.component.WateriSnackbarHost
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R

/**
 * Frame of every settings sub-screen with accessible back navigation, a title, an optional
 * text [action] on the right ("Add"), and a scrolling column with page gutters. [message] is shown once
 * as a snackbar, then [onMessageShown] clears it.
 */
@Composable
internal fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
    message: String? = null,
    onMessageShown: () -> Unit = {},
    footer: (@Composable () -> Unit)? = null,
    scrollState: ScrollState = rememberScrollState(),
    pinned: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = WateriTheme.colors
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            onMessageShown()
        }
    }
    Box(modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize().statusBarsPadding().imePadding()) {
            SettingsTopBar(title, onBack, action, onAction)
            if (pinned != null) {
                Box(Modifier.fillMaxWidth().padding(horizontal = WateriTheme.spacing.screen)) { pinned() }
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = WateriTheme.spacing.screen),
            ) {
                content()
                Spacer(Modifier.height(32.dp))
                if (footer == null) Spacer(Modifier.navigationBarsPadding())
            }
            if (footer != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = WateriTheme.spacing.screen, vertical = 12.dp),
                ) { footer() }
            }
        }
        WateriSnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
    }
}

@Composable
internal fun SettingsTopBar(title: String, onBack: () -> Unit, action: String? = null, onAction: () -> Unit = {}) {
    val colors = WateriTheme.colors
    val backLabel = stringResource(R.string.settings_back)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleAction(WateriIcons.Ui.back, backLabel, onBack)
        Text(
            title,
            style = WateriTheme.typography.title,
            color = colors.text,
            maxLines = 2,
            autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = 23.sp),
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 12.dp, end = 6.dp).semantics { heading() },
        )
        if (action != null) {
            Text(
                action,
                style = WateriTheme.typography.label,
                color = colors.primary,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .wateriClickable(onClick = onAction)
                    .padding(vertical = 4.dp)
                    .background(colors.primaryContainer, WateriTheme.shapes.medium)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}
