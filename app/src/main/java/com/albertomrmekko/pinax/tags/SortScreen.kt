package com.albertomrmekko.pinax.tags

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
internal fun SortScreen(state: TagTypesState, viewModel: TagTypesViewModel, isDark: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    val scroll = rememberLazyListState()
    var draggedKey by remember { mutableStateOf<String?>(null) }
    var viewportTop by remember { mutableFloatStateOf(0f) }
    var viewportBottom by remember { mutableFloatStateOf(0f) }
    val edge = with(LocalDensity.current) { 48.dp.toPx() }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BackButton(onClick = onBack, enabled = !state.busy)
        Text("Configurar ordenación", style = MaterialTheme.typography.headlineMedium)
        if (state.sortError) Text("No se ha podido guardar la ordenación. Inténtalo de nuevo.", color = MaterialTheme.colorScheme.error)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth().onGloballyPositioned {
                viewportTop = it.positionInRoot().y
                viewportBottom = viewportTop + it.size.height
            },
            state = scroll,
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            if (state.sortDraft.isEmpty()) item { Text("Todavía no hay grupos de etiquetas para ordenar.") }
            else {
                item(key = "types-header") { Text("Prioridad de los grupos", modifier = Modifier.padding(bottom = 8.dp), style = MaterialTheme.typography.titleMedium) }
                itemsIndexed(state.sortDraft, key = { _, row -> "type-${row.type.id}" }) { index, row ->
                    val rowKey = "type-${row.type.id}"
                    val outline = MaterialTheme.colorScheme.outline
                    ReorderRow(row.type.name, null, isDark, !state.busy, scroll, viewportTop, viewportBottom, edge,
                        (if (draggedKey == rowKey) Modifier.zIndex(1f) else Modifier.animateItem())
                            .groupBorder(outline, top = index == 0, bottom = index == state.sortDraft.lastIndex).padding(horizontal = 12.dp),
                        onDragState = { active -> draggedKey = if (active) rowKey else null },
                    ) { direction -> viewModel.moveSortType(row.type.id, direction) }
                }
                item(key = "tags-header") { Text("Orden de las etiquetas", modifier = Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium) }
                state.sortDraft.forEach { row ->
                    item(key = "tags-${row.type.id}") {
                        val outline = MaterialTheme.colorScheme.outline
                        Text(row.type.name, style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.animateItem().padding(top = 8.dp).fillMaxWidth()
                                .groupBorder(outline, top = true, bottom = row.tags.isEmpty()).padding(12.dp))
                    }
                    items(row.tags, key = { "tag-${it.id}" }) { tag ->
                        val rowKey = "tag-${tag.id}"
                        val outline = MaterialTheme.colorScheme.outline
                        ReorderRow(tag.name, tag.color, isDark, !state.busy, scroll, viewportTop, viewportBottom, edge,
                            (if (draggedKey == rowKey) Modifier.zIndex(1f) else Modifier.animateItem())
                                .groupBorder(outline, top = false, bottom = row.tags.last().id == tag.id).padding(horizontal = 12.dp),
                            onDragState = { active -> draggedKey = if (active) rowKey else null },
                        ) { direction -> viewModel.moveSortTag(row.type.id, tag.id, direction) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = onBack, enabled = !state.busy) { Text("Cancelar") }
            Button(onClick = onSave, enabled = !state.busy && !state.loading) { Text("Guardar") }
        }
    }
}

private fun Modifier.groupBorder(color: Color, top: Boolean, bottom: Boolean): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    val half = stroke / 2
    val right = size.width - half
    val bottomEdge = size.height - half
    val radius = minOf(8.dp.toPx(), size.height / 2, size.width / 2)
    val path = Path().apply {
        moveTo(half, if (top) radius else 0f)
        if (top) {
            quadraticTo(half, half, radius, half)
            lineTo(right - radius, half)
            quadraticTo(right, half, right, radius)
        } else {
            moveTo(right, 0f)
        }
        lineTo(right, if (bottom) bottomEdge - radius else size.height)
        if (bottom) {
            quadraticTo(right, bottomEdge, right - radius, bottomEdge)
            lineTo(radius, bottomEdge)
            quadraticTo(half, bottomEdge, half, bottomEdge - radius)
        } else {
            moveTo(half, size.height)
        }
        lineTo(half, if (top) radius else 0f)
    }
    drawPath(path, color, style = Stroke(width = stroke))
}

@Composable
private fun ReorderRow(name: String, color: String?, isDark: Boolean, enabled: Boolean, scroll: androidx.compose.foundation.lazy.LazyListState, viewportTop: Float, viewportBottom: Float, edge: Float, modifier: Modifier = Modifier, onDragState: (Boolean) -> Unit, onMove: (Int) -> Unit) {
    var rowHeight by remember { mutableIntStateOf(1) }
    var handleTop by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var rowTop by remember { mutableFloatStateOf(0f) }
    var startRowTop by remember { mutableFloatStateOf(0f) }
    var startPointerY by remember { mutableFloatStateOf(0f) }
    var pointerY by remember { mutableFloatStateOf(0f) }
    val settleOffset = remember { Animatable(0f) }
    val dragOffset = startRowTop + pointerY - startPointerY - rowTop
    val currentMove by rememberUpdatedState(onMove)
    val currentTop by rememberUpdatedState(viewportTop)
    val currentBottom by rememberUpdatedState(viewportBottom)
    val scope = rememberCoroutineScope()
    Box(modifier.fillMaxWidth().onGloballyPositioned { rowTop = it.positionInRoot().y }.onSizeChanged { rowHeight = it.height }) {
        Surface(
            modifier = Modifier.fillMaxWidth().graphicsLayer { translationY = if (dragging) dragOffset else settleOffset.value },
            shape = RoundedCornerShape(8.dp),
            tonalElevation = if (dragging) 4.dp else 0.dp,
            shadowElevation = if (dragging) 6.dp else 0.dp,
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                if (color != null) TagSwatch(color, isDark)
                Text(name, Modifier.weight(1f))
                Text(
                    if (dragging) "↕" else "☰",
                    modifier = Modifier.padding(12.dp).onGloballyPositioned { handleTop = it.positionInRoot().y }
                        .semantics {
                            contentDescription = "Reordenar $name"
                            if (enabled) customActions = listOf(
                                CustomAccessibilityAction("Subir $name") { currentMove(-1); true },
                                CustomAccessibilityAction("Bajar $name") { currentMove(1); true },
                            )
                        }
                        .pointerInput(enabled) {
                            if (!enabled) return@pointerInput
                            var displacement = 0f
                            var autoScroll: kotlinx.coroutines.Job? = null
                            fun moveRows(delta: Float) {
                                displacement += delta
                                val height = rowHeight.coerceAtLeast(1).toFloat()
                                while (displacement >= height) { currentMove(1); displacement -= height }
                                while (displacement <= -height) { currentMove(-1); displacement += height }
                            }
                            detectDragGesturesAfterLongPress(
                                onDragStart = { offset ->
                                    dragging = true
                                    onDragState(true)
                                    displacement = 0f
                                    pointerY = handleTop + offset.y
                                    startPointerY = pointerY
                                    startRowTop = rowTop
                                    autoScroll = scope.launch {
                                        while (isActive) {
                                            val speed = when {
                                                pointerY < currentTop + edge -> -edge / 5
                                                pointerY > currentBottom - edge -> edge / 5
                                                else -> 0f
                                            }
                                            if (speed != 0f) moveRows(scroll.scrollBy(speed))
                                            delay(16)
                                        }
                                    }
                                },
                                onDragEnd = {
                                    autoScroll?.cancel()
                                    val offset = startRowTop + pointerY - startPointerY - rowTop
                                    scope.launch { settleOffset.snapTo(offset); dragging = false; onDragState(false); settleOffset.animateTo(0f, spring()) }
                                },
                                onDragCancel = {
                                    autoScroll?.cancel()
                                    val offset = startRowTop + pointerY - startPointerY - rowTop
                                    scope.launch { settleOffset.snapTo(offset); dragging = false; onDragState(false); settleOffset.animateTo(0f, spring()) }
                                },
                                onDrag = { change, amount -> change.consume(); pointerY += amount.y; moveRows(amount.y) },
                            )
                        },
                )
            }
        }
    }
}
