package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Snackbars in Wateri's colours: inverse surface, accent action. A swipe to either side dismisses one early.
 *
 * [contentPadding] sits inside the swiped area, so a dismissed bar leaves the screen completely.
 */
@Composable
fun WateriSnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
) {
    SnackbarHost(state, modifier) { data ->
        // Each message starts centred, even right after another was swiped away.
        key(data) {
            SwipeToDismissBox(
                state = rememberSwipeToDismissBoxState(),
                backgroundContent = {},
                onDismiss = { data.dismiss() },
            ) { WateriSnackbar(data, Modifier.padding(contentPadding)) }
        }
    }
}

@Composable
private fun WateriSnackbar(data: SnackbarData, modifier: Modifier) {
    val colors = WateriTheme.colors
    Snackbar(
        shape = WateriTheme.shapes.medium,
        containerColor = colors.text,
        contentColor = colors.background,
        action = data.visuals.actionLabel?.let { label ->
            { SecondaryButton(label, onClick = { data.performAction() }, Modifier.padding(4.dp)) }
        },
        modifier = modifier,
    ) {
        Text(data.visuals.message, style = WateriTheme.typography.bodySmall)
    }
}
