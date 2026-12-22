package com.albertomrmekko.pinax.tags

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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
        TextButton(onClick = onBack, enabled = !state.busy) { Text("Volver") }
        Text("Configurar ordenación", style = MaterialTheme.typography.headlineMedium)
        Text("Mantén pulsado el símbolo y arrastra para cambiar el orden.")
        if (state.sortError) Text("No se ha podido guardar la ordenación. Inténtalo de nuevo.", color = MaterialTheme.colorScheme.error)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth().onGloballyPositioned {
                viewportTop = it.positionInRoot().y
                viewportBottom = viewportTop + it.size.height
            },
            state = scroll,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.sortDraft.isEmpty()) item { Text("Todavía no hay tipos de etiquetas para ordenar.") }
            else {
                item(key = "types-header") { Text("Prioridad de los tipos", style = MaterialTheme.typography.titleMedium) }
                items(state.sortDraft, key = { "type-${it.type.id}" }) { row ->
                    val rowKey = "type-${row.type.id}"
                    ReorderRow(row.type.name, null, isDark, !state.busy, scroll, viewportTop, viewportBottom, edge,
                        if (draggedKey == rowKey) Modifier.zIndex(1f) else Modifier.animateItem(),
                        onDragState = { active -> draggedKey = if (active) rowKey else null },
                    ) { direction -> viewModel.moveSortType(row.type.id, direction) }
                }
                item(key = "tags-header") { Text("Orden de las etiquetas", style = MaterialTheme.typography.titleMedium) }
                state.sortDraft.forEach { row ->
                    item(key = "tags-${row.type.id}") { Text(row.type.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.animateItem()) }
                    items(row.tags, key = { "tag-${it.id}" }) { tag ->
                        val rowKey = "tag-${tag.id}"
                        ReorderRow(tag.name, tag.color, isDark, !state.busy, scroll, viewportTop, viewportBottom, edge,
                            if (draggedKey == rowKey) Modifier.zIndex(1f) else Modifier.animateItem(),
                            onDragState = { active -> draggedKey = if (active) rowKey else null },
                        ) { direction -> viewModel.moveSortTag(row.type.id, tag.id, direction) }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSave, enabled = !state.busy && !state.loading) { Text("Guardar") }
            OutlinedButton(onClick = onBack, enabled = !state.busy) { Text("Cancelar") }
        }
    }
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
