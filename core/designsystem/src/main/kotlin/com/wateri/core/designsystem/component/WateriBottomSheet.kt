package com.wateri.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * House modal sheet (icon/colour pickers, name entry, number pads, option lists): background-tinted, 28 dp top
 * corners, slim handle, always fully expanded. Pair with [SheetHeader]. Callers need no experimental opt-in.
 *
 * Layout: the content scrolls ([verticalScroll], no overscroll stretch), so it is always measured at its natural
 * height; a sheet taller than the window scrolls instead of clipping, and a `FlowRow` never drops a line because
 * a few px of height went missing. System bars come from [rememberSheetInsets], read once in the calling window
 * and passed in as fixed values: the sheet stops below the status bar and pads the navigation bar; M3 pads the
 * keyboard on its own container. Nothing in the sheet depends on where the sheet currently is. Do not add
 * `navigationBarsPadding()`, `statusBarsPadding()` or `imePadding()` inside.
 *
 * Gestures: the M3 sheet drag is off; [SheetDrag] moves the sheet down from the handle strip or from content that
 * is scrolled to its top, never above its resting place, and closes it past 96 dp or on a downward fling. Scrim
 * tap and Back still close it through M3.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WateriBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = WateriTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val insets = rememberSheetInsets()
    // The sheet sees only stable lambdas, whatever the caller passes on each recomposition.
    val currentDismiss by rememberUpdatedState(onDismissRequest)
    val currentContent by rememberUpdatedState(content)
    val density = LocalDensity.current
    val drag = remember(scope, density) {
        SheetDrag(
            scope = scope,
            dismissDistance = with(density) { DismissDistance.toPx() },
            dismissVelocity = with(density) { DismissVelocity.toPx() },
            onDismiss = {
                sheetState.hide()
                currentDismiss()
            },
        )
    }
    val dismiss = remember { { currentDismiss() } }
    val bottomInsets: @Composable () -> WindowInsets = remember(insets) { { insets.bottom } }
    val handle: @Composable () -> Unit = remember(drag) { { DragHandle(drag) } }
    val body: @Composable ColumnScope.() -> Unit = remember(drag) {
        { SheetBody(drag.connection) { currentContent() } }
    }
    ModalBottomSheet(
        onDismissRequest = dismiss,
        modifier = modifier
            .padding(top = insets.top)
            .graphicsLayer { translationY = drag.offset },
        sheetState = sheetState,
        sheetGesturesEnabled = false,
        shape = WateriTheme.shapes.sheet,
        containerColor = colors.background,
        contentColor = colors.text,
        scrimColor = colors.scrim,
        contentWindowInsets = bottomInsets,
        dragHandle = handle,
        content = body,
    )
}

/**
 * The sheet's content column: scrolls without an overscroll stretch, so children are always measured at their
 * natural height, and hands pulls it cannot scroll to [drag] (see [SheetDrag.connection]).
 */
@Composable
internal fun SheetBody(drag: NestedScrollConnection, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .nestedScroll(drag)
            .verticalScroll(rememberScrollState(), overscrollEffect = null)
            .padding(bottom = 16.dp),
        content = content,
    )
}

/** Full-width grab strip with the slim handle; drags go to [drag]. */
@Composable
private fun DragHandle(drag: SheetDrag) {
    Box(
        Modifier
            .fillMaxWidth()
            .draggable(
                state = rememberDraggableState { delta -> drag.drag(delta) },
                orientation = Orientation.Vertical,
                onDragStopped = { velocity -> drag.release(velocity) },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .padding(top = 10.dp, bottom = 4.dp)
                .size(width = 44.dp, height = 5.dp)
                .clip(WateriTheme.shapes.pill)
                .background(WateriTheme.colors.outline),
        )
    }
}

private val DismissDistance = 96.dp
private val DismissVelocity = 800.dp

/**
 * Sheet title with a close action at the start and a filled check at the end when
 * [onConfirm] is given. Both buttons are 48 dp targets with spoken labels.
 */
@Composable
fun SheetHeader(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
) {
    val colors = WateriTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton(
            R.drawable.ui_close,
            stringResource(R.string.ds_close),
            colors.surfaceVariant,
            colors.text,
            onClose,
        )
        Text(
            title,
            style = WateriTheme.typography.title,
            color = colors.text,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (onConfirm != null) {
            RoundIconButton(
                R.drawable.ui_check,
                stringResource(R.string.ds_done),
                colors.primary,
                colors.onPrimary,
                onConfirm,
                Modifier.alpha(if (confirmEnabled) 1f else 0.4f),
                confirmEnabled,
            )
        } else {
            Box(Modifier.width(48.dp))
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: Int,
    label: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .size(48.dp)
            .wateriClickable(enabled = enabled, pressedScale = 0.9f, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(WateriTheme.shapes.circle)
                .background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), null, Modifier.size(16.dp), tint = content)
        }
    }
}

@ThemePreviews
@Composable
private fun SheetHeaderPreview() = PreviewSurface {
    Column {
        SheetHeader("Icon", onClose = {}, onConfirm = {})
        Box(Modifier.height(8.dp))
        SheetHeader("Your name", onClose = {}, onConfirm = {}, confirmEnabled = false)
    }
}
