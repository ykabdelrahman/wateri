package com.wateri.feature.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R

/**
 * A short list (cups, active drinks) reordered by dragging each row's handle. Rows swap live as the
 * dragged row crosses half of its neighbour; [onReorder] receives the final key order once on release.
 * Tapping the handle opens step controls. The same moves are available as accessibility actions.
 */
@Composable
internal fun <T> ReorderableColumn(
    items: List<T>,
    key: (T) -> Any,
    label: @Composable (T) -> String,
    onReorder: (List<Any>) -> Unit,
    modifier: Modifier = Modifier,
    row: @Composable (item: T, handle: @Composable () -> Unit) -> Unit,
) {
    val order = remember { mutableStateListOf<T>() }
    val latestItems by rememberUpdatedState(items)
    var dragging by remember { mutableStateOf<Any?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    val heights = remember { mutableStateMapOf<Any, Int>() }
    LaunchedEffect(items) {
        if (dragging == null) {
            order.clear()
            order.addAll(items)
        }
    }
    val upLabel = stringResource(R.string.settings_move_up)
    val downLabel = stringResource(R.string.settings_move_down)
    fun move(from: Int, to: Int) {
        if (from == to || to !in order.indices) return
        order.add(to, order.removeAt(from))
    }
    fun step(k: Any, delta: Int): Boolean {
        val at = order.indexOfFirst { key(it) == k }
        if (at + delta !in order.indices) return false
        move(at, at + delta)
        onReorder(order.map(key))
        return true
    }
    fun dragBy(k: Any, dy: Float) {
        offset += dy
        val index = order.indexOfFirst { key(it) == k }
        val next = order.getOrNull(index + 1)?.let { heights[key(it)] } ?: 0
        val previous = order.getOrNull(index - 1)?.let { heights[key(it)] } ?: 0
        if (offset > next / 2f && index < order.lastIndex) {
            move(index, index + 1)
            offset -= next
        } else if (-offset > previous / 2f && index > 0) {
            move(index, index - 1)
            offset += previous
        }
    }
    val colors = WateriTheme.colors
    Column(modifier) {
        order.forEachIndexed { index, item ->
            val k = key(item)
            key(k) {
                val isDragging = dragging == k
                Box(
                    Modifier
                        .onSizeChanged { heights[k] = it.height }
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragging) offset else 0f
                            shadowElevation = if (isDragging) 12.dp.toPx() else 0f
                            shape = RoundedCornerShape(12.dp)
                        }
                        .background(colors.card)
                        .semantics {
                            customActions = buildList {
                                if (index > 0) add(CustomAccessibilityAction(upLabel) { step(k, -1) })
                                if (index < order.lastIndex) add(CustomAccessibilityAction(downLabel) { step(k, 1) })
                            }
                        },
                ) {
                    Column {
                        if (index > 0) SettingsDivider(inset = true)
                        row(item) {
                            if (order.size > 1) {
                                DragHandle(
                                    label = stringResource(R.string.settings_move_item, label(item)),
                                    canMoveUp = index > 0,
                                    canMoveDown = index < order.lastIndex,
                                    onMove = { delta -> step(k, delta) },
                                    modifier = Modifier.pointerInput(k) {
                                        detectDragGestures(
                                            onDragStart = {
                                                dragging = k
                                                offset = 0f
                                            },
                                            onDrag = { change, amount ->
                                                change.consume()
                                                dragBy(k, amount.y)
                                            },
                                            onDragEnd = {
                                                dragging = null
                                                offset = 0f
                                                onReorder(order.map(key))
                                            },
                                            onDragCancel = {
                                                order.clear()
                                                order.addAll(latestItems)
                                                dragging = null
                                                offset = 0f
                                            },
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DragHandle(
    label: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMove: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    var open by remember { mutableStateOf(false) }
    Box {
        Box(
            modifier.size(48.dp).wateriClickable { open = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.settings_ic_drag), label, Modifier.size(22.dp), tint = colors.textMuted)
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = WateriTheme.shapes.medium,
            containerColor = colors.card,
        ) {
            listOf(-1, 1).forEach { delta ->
                val up = delta == -1
                val allowed = if (up) canMoveUp else canMoveDown
                if (allowed) {
                    val title = stringResource(if (up) R.string.settings_move_up else R.string.settings_move_down)
                    DropdownMenuItem(
                        text = { Text(title, color = colors.text, style = WateriTheme.typography.label) },
                        onClick = {
                            open = false
                            onMove(delta)
                        },
                    )
                }
            }
        }
    }
}
