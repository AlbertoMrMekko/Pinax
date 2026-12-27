package com.albertomrmekko.pinax.tags

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.albertomrmekko.pinax.collections.CollectionsScreen
import com.albertomrmekko.pinax.collections.CollectionsViewModel
import com.albertomrmekko.pinax.data.TagColor
import com.albertomrmekko.pinax.data.TagFilter

@Composable
internal fun PinaxNavigation(collections: CollectionsViewModel, tags: TagTypesViewModel, isDark: Boolean, onExport: () -> Unit, exportEnabled: Boolean, onImport: () -> Unit, importEnabled: Boolean, onThemeChange: (Boolean) -> Unit) {
    // NavDisplay may retain an entry while its parent recomposes with new values.
    val currentDark = rememberUpdatedState(isDark)
    val currentExportEnabled = rememberUpdatedState(exportEnabled)
    val currentImportEnabled = rememberUpdatedState(importEnabled)
    val currentThemeChange = rememberUpdatedState(onThemeChange)
    val currentExport = rememberUpdatedState(onExport)
    val currentImport = rememberUpdatedState(onImport)
    val backStack = rememberSaveable { mutableStateListOf("collections") }
    var title by rememberSaveable { mutableStateOf("") }
    var collectionId by rememberSaveable { mutableLongStateOf(0L) }
    var selectedItemId by rememberSaveable { mutableLongStateOf(0L) }
    val state by tags.state.collectAsState()
    LaunchedEffect(collectionId) {
        if (collectionId != 0L && state.collectionId != collectionId) {
            if (backStack.lastOrNull() in listOf("editor", "sort")) backStack.removeAt(backStack.lastIndex)
            tags.open(collectionId)
        }
    }
    // Completion callbacks can run before Compose observes the latest state.
    fun back() {
        if (tags.state.value.busy) return
        if (backStack.lastOrNull() == "items") tags.clearSearchAndFilters()
        popBackStack(backStack, false)
    }
    NavDisplay(backStack = backStack, onBack = { back() }, entryProvider = { key ->
        NavEntry(key) {
            when (key) {
                "collections" -> CollectionsScreen(collections, currentDark.value, { currentThemeChange.value(it) }, { currentExport.value() }, currentExportEnabled.value, { currentImport.value() }, currentImportEnabled.value) { id, name -> title = name; collectionId = id; tags.open(id); backStack.add("items") }
                "items" -> CollectionEntryScreen(title, state, tags, currentDark.value, onBack = { back() }, onTypes = { tags.clearSearchAndFilters(); backStack.add("types") }, onSort = { tags.clearSearchAndFilters(); tags.startSort(); backStack.add("sort") }, onCreateItem = { tags.clearSearchAndFilters(); tags.startItem(); backStack.add("item_create") }, onOpenItem = { tags.clearItemError(); selectedItemId = it; backStack.add("item_detail") })
                "item_create" -> ItemCreateScreen(state, tags, currentDark.value, onBack = { tags.clearItemError(); back() }, onSave = { tags.createItem { back() } })
                "item_detail" -> ItemDetailScreen(state, selectedItemId, currentDark.value, onBack = { back() }, onSelect = { typeId, tagId -> tags.selectItemTag(selectedItemId, typeId, tagId) }, onDelete = { tags.deleteItem(selectedItemId) { back() } })
                "types" -> TagTypesList(state, currentDark.value, onBack = { back() }, onCreate = { tags.edit(null); backStack.add("editor") }, onEdit = { tags.edit(it); backStack.add("editor") }, onDelete = tags::delete)
                "editor" -> TagTypeEditor(state, currentDark.value, tags, onBack = { back() }, onSave = { tags.save { back() } })
                "sort" -> SortScreen(state, tags, currentDark.value, onBack = { back() }, onSave = { tags.saveSort { back() } })
            }
        }
    })
}

@Composable
private fun CollectionEntryScreen(title: String, state: TagTypesState, viewModel: TagTypesViewModel, isDark: Boolean, onBack: () -> Unit, onTypes: () -> Unit, onSort: () -> Unit, onCreateItem: () -> Unit, onOpenItem: (Long) -> Unit) {
    val visibleItems = state.visibleItems
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("Volver") }
        Text(title, style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(value = state.search, onValueChange = viewModel::setSearch, label = { Text("Buscar elemento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::openFilters, enabled = !state.loading && !state.error) { Text("Filtros") }
            if (state.hasActiveCriteria) TextButton(onClick = viewModel::clearSearchAndFilters) { Text("Limpiar") }
        }
        Button(onClick = onCreateItem, enabled = !state.loading && !state.busy) { Text("Crear elemento") }
        Button(onClick = onTypes) { Text("Tipos de etiquetas") }
        Button(onClick = onSort, enabled = !state.loading && !state.busy && !state.error) { Text("Configurar ordenación") }
        if (state.loading) CircularProgressIndicator()
        else if (state.error) Text("No se ha podido cargar la colección.", color = MaterialTheme.colorScheme.error)
        else if (state.items.isEmpty() && !state.hasActiveCriteria) Text("Todavía no hay elementos.")
        else if (visibleItems.isEmpty()) Text("No hay elementos que coincidan con la búsqueda y los filtros.")
        else LazyColumn { items(visibleItems.size) { index -> val item = visibleItems[index]; Text(item.name, modifier = Modifier.fillMaxWidth().clickable { onOpenItem(item.id) }.padding(vertical = 12.dp)) } }
    }
    if (state.filterPanelOpen) FilterPanel(state, viewModel, isDark)
}

@Composable
private fun FilterPanel(state: TagTypesState, viewModel: TagTypesViewModel, isDark: Boolean) {
    AlertDialog(
        onDismissRequest = viewModel::cancelFilters,
        title = { Text("Filtros") },
        text = {
            Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.rows.isEmpty()) Text("Esta colección no tiene tipos de etiquetas.")
                state.rows.forEach { row ->
                    var expanded by remember(row.type.id) { mutableStateOf(false) }
                    val filter = state.filterDraft[row.type.id]
                    val selected = when (filter) {
                        null -> "Todas"
                        TagFilter.Untagged -> "Sin etiqueta"
                        is TagFilter.Tagged -> row.tags.firstOrNull { it.id == filter.tagId }?.name ?: "Todas"
                    }
                    Column {
                        Text(row.type.name, style = MaterialTheme.typography.titleMedium)
                        Box {
                            OutlinedButton(onClick = { expanded = true }) { Text(selected) }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                DropdownMenuItem(text = { Text("Todas") }, onClick = { viewModel.selectFilter(row.type.id, null); expanded = false })
                                DropdownMenuItem(text = { Text("Sin etiqueta") }, onClick = { viewModel.selectFilter(row.type.id, TagFilter.Untagged); expanded = false })
                                row.tags.forEach { tag ->
                                    DropdownMenuItem(text = { Row { TagSwatch(tag.color, isDark); Text(tag.name) } }, onClick = { viewModel.selectFilter(row.type.id, TagFilter.Tagged(tag.id)); expanded = false })
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = viewModel::applyFilters) { Text("Aplicar") } },
        dismissButton = { TextButton(onClick = viewModel::cancelFilters) { Text("Cancelar") } },
    )
}

@Composable
private fun ItemCreateScreen(state: TagTypesState, viewModel: TagTypesViewModel, isDark: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack, enabled = !state.busy) { Text("Volver") }
        Text("Crear elemento", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(value = state.itemName, onValueChange = viewModel::setItemName, label = { Text("Nombre del elemento") }, singleLine = true, modifier = Modifier.fillMaxWidth(), isError = state.itemError != null)
        state.rows.forEach { row ->
            ItemTagSelector(row, state.itemDraftAssignments[row.type.id], isDark, !state.busy) { viewModel.selectDraftTag(row.type.id, it) }
        }
        state.itemError?.let { ItemErrorText(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSave, enabled = !state.busy) { Text("Guardar") }
            OutlinedButton(onClick = onBack, enabled = !state.busy) { Text("Cancelar") }
        }
    }
}

@Composable
private fun ItemDetailScreen(state: TagTypesState, itemId: Long, isDark: Boolean, onBack: () -> Unit, onSelect: (Long, Long?) -> Unit, onDelete: () -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    val item = state.items.firstOrNull { it.id == itemId }
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack, enabled = !state.busy) { Text("Volver") }
        if (state.loading) CircularProgressIndicator()
        else if (item == null) Text("No se ha encontrado el elemento.")
        else {
            Text(item.name, style = MaterialTheme.typography.headlineMedium)
            state.rows.forEach { row ->
                val selected = state.assignments.firstOrNull { it.itemId == itemId && it.tagTypeId == row.type.id }?.tagId
                ItemTagSelector(row, selected, isDark, !state.busy) { onSelect(row.type.id, it) }
            }
            if (!confirming) state.itemError?.let { ItemErrorText(it) }
            Button(onClick = { confirming = true }, enabled = !state.busy) { Text("Eliminar elemento") }
        }
    }
    if (confirming) AlertDialog(
        onDismissRequest = { if (!state.busy) confirming = false },
        title = { Text("Eliminar elemento") },
        text = { Column { Text("Se eliminará definitivamente el elemento y sus asociaciones. ¿Quieres continuar?"); state.itemError?.let { ItemErrorText(it) } } },
        confirmButton = { TextButton(onClick = onDelete, enabled = !state.busy) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = { confirming = false }, enabled = !state.busy) { Text("Cancelar") } },
    )
}

@Composable
private fun ItemTagSelector(row: TypeRow, selected: Long?, isDark: Boolean, enabled: Boolean, onSelect: (Long?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(row.type.name, style = MaterialTheme.typography.titleMedium)
        Box {
            OutlinedButton(onClick = { expanded = true }, enabled = enabled) {
                row.tags.firstOrNull { it.id == selected }?.let { TagSwatch(it.color, isDark) }
                Text(row.tags.firstOrNull { it.id == selected }?.name ?: "No seleccionada")
            }
            DropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(text = { Text("No seleccionada") }, onClick = { expanded = false; onSelect(null) })
                row.tags.forEach { tag ->
                    DropdownMenuItem(text = { Row { TagSwatch(tag.color, isDark); Text(tag.name) } }, onClick = { expanded = false; onSelect(tag.id) })
                }
            }
        }
    }
}

@Composable
private fun ItemErrorText(error: ItemError) {
    val message = when (error) {
        ItemError.INVALID_NAME -> "Introduce un nombre válido de hasta 50 caracteres, sin emojis."
        ItemError.DUPLICATE_NAME -> "Ya existe un elemento con ese nombre en esta colección."
        ItemError.OPERATION_FAILED -> "No se ha podido completar la operación. Inténtalo de nuevo."
    }
    Text(message, color = MaterialTheme.colorScheme.error)
}

@Composable
private fun TagTypesList(state: TagTypesState, isDark: Boolean, onBack: () -> Unit, onCreate: () -> Unit, onEdit: (TypeRow) -> Unit, onDelete: (Long, () -> Unit) -> Unit) {
    var deleting by rememberSaveable { mutableLongStateOf(0L) }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack, enabled = !state.busy) { Text("Volver") }
        Text("Tipos de etiquetas", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onCreate, enabled = !state.busy) { Text("Crear tipo") }
        if (state.error) Text("No se ha podido completar la operación.", color = MaterialTheme.colorScheme.error)
        if (state.rows.isEmpty() && !state.loading) Text("Todavía no hay tipos de etiquetas.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.rows.size) { index ->
                val row = state.rows[index]
                Column {
                    Text(row.type.name, style = MaterialTheme.typography.titleMedium)
                    row.tags.forEach { tag -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { TagSwatch(tag.color, isDark); Text(tag.name) } }
                    Row { TextButton(onClick = { onEdit(row) }, enabled = !state.busy) { Text("Editar") }; TextButton(onClick = { deleting = row.type.id }, enabled = !state.busy) { Text("Eliminar") } }
                }
            }
        }
    }
    if (deleting != 0L) AlertDialog(onDismissRequest = { if (!state.busy) deleting = 0 }, title = { Text("Eliminar tipo") }, text = { Text("Se eliminarán el tipo, sus etiquetas y sus asociaciones. ¿Quieres continuar?") }, confirmButton = { TextButton(enabled = !state.busy, onClick = { onDelete(deleting) { deleting = 0 } }) { Text("Eliminar") } }, dismissButton = { TextButton(enabled = !state.busy, onClick = { deleting = 0 }) { Text("Cancelar") } })
}

@Composable
private fun TagTypeEditor(state: TagTypesState, isDark: Boolean, viewModel: TagTypesViewModel, onBack: () -> Unit, onSave: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack, enabled = !state.busy) { Text("Volver") }
        Text(if (state.editing == null) "Crear tipo" else "Editar tipo", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(value = state.name, onValueChange = viewModel::setName, label = { Text("Nombre del tipo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (state.error) Text("Revisa los nombres y colores. El tipo debe tener al menos una etiqueta y los nombres no pueden estar repetidos.", color = MaterialTheme.colorScheme.error)
        Button(onClick = viewModel::addTag, enabled = !state.busy) { Text("Añadir etiqueta") }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(state.tags) { index, tag ->
                Column {
                    OutlinedTextField(value = tag.name, onValueChange = { viewModel.updateTag(index, tag.copy(name = it)) }, label = { Text("Nombre de la etiqueta") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorSelector(tag.color, isDark) { viewModel.updateTag(index, tag.copy(color = it)) }
                        TextButton(onClick = { viewModel.removeTag(index) }, enabled = !state.busy) { Text("Quitar etiqueta") }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSave, enabled = !state.busy) { Text("Guardar") }
            OutlinedButton(onClick = onBack, enabled = !state.busy) { Text("Cancelar") }
        }
    }
}

@Composable
private fun ColorSelector(selected: String, isDark: Boolean, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { TagSwatch(selected, isDark); Text(colorName(selected)) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            TagColor.entries.forEach { color -> DropdownMenuItem(text = { Row { TagSwatch(color.name, isDark); Text(colorName(color.name)) } }, onClick = { onSelect(color.name); expanded = false }) }
        }
    }
}

@Composable
internal fun TagSwatch(key: String, isDark: Boolean) {
    val color = TagColor.entries.firstOrNull { it.name == key } ?: return
    val rgb = if (isDark) color.darkRgb else color.lightRgb
    Box(Modifier.padding(4.dp).size(18.dp).background(Color(0xFF000000L or rgb), CircleShape))
}

private fun colorName(key: String): String = when (key) {
    "YELLOW" -> "Amarillo"; "RED" -> "Rojo"; "BLUE" -> "Azul"; "GREEN" -> "Verde"
    "PURPLE" -> "Morado"; "ORANGE" -> "Naranja"; "BROWN" -> "Marrón"; "PINK" -> "Rosa"
    else -> key
}
