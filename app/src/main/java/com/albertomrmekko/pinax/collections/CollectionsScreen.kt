package com.albertomrmekko.pinax.collections

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.albertomrmekko.pinax.R

@Composable
internal fun CollectionsScreen(viewModel: CollectionsViewModel, isDark: Boolean = true, onThemeChange: (Boolean) -> Unit = {}, onExport: () -> Unit = {}, exportEnabled: Boolean = false, onImport: () -> Unit = {}, importEnabled: Boolean = false, onOpen: (Long, String) -> Unit = { _, _ -> }) {
    val state by viewModel.state.collectAsState()
    var editMode by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableLongStateOf(0L) }
    var deletingId by rememberSaveable { mutableLongStateOf(0L) }
    var dialogOpen by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.collections_title), style = MaterialTheme.typography.headlineMedium)
            if (!editMode) Box {
                IconButton(onClick = { settingsOpen = true }) {
                    Icon(painterResource(R.drawable.ic_settings), contentDescription = stringResource(R.string.settings))
                }
                DropdownMenu(expanded = settingsOpen, onDismissRequest = { settingsOpen = false }) {
                    DropdownMenuItem(text = { Text(stringResource(if (isDark) R.string.theme_light else R.string.theme_dark)) }, onClick = { onThemeChange(!isDark); settingsOpen = false })
                    DropdownMenuItem(text = { Text(stringResource(R.string.import_data)) }, onClick = { settingsOpen = false; onImport() }, enabled = importEnabled && !state.busy && !state.loading)
                    DropdownMenuItem(text = { Text(stringResource(R.string.export_data)) }, onClick = { settingsOpen = false; onExport() }, enabled = exportEnabled && !state.busy && !state.loading)
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth()) {
            if (state.loading) CircularProgressIndicator()
            else if (state.error == CollectionError.OPERATION_FAILED && !dialogOpen && deletingId == 0L) {
                Text(stringResource(R.string.operation_failed), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::refresh) { Text(stringResource(R.string.retry)) }
            } else if (state.collections.isEmpty()) Text(stringResource(R.string.empty_collections))
            if (state.collections.isNotEmpty()) {
                val shape = RoundedCornerShape(8.dp)
                LazyColumn(Modifier.fillMaxWidth().clip(shape).border(1.dp, MaterialTheme.colorScheme.outline, shape)) {
                    itemsIndexed(state.collections, key = { _, collection -> collection.id }) { index, collection ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(collection.name, modifier = Modifier.weight(1f).clickable(enabled = !editMode) { onOpen(collection.id, collection.name) }.padding(vertical = 18.dp), style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp))
                            if (editMode) {
                            IconButton(onClick = { editingId = collection.id; name = collection.name; viewModel.clearError(); dialogOpen = true }, enabled = !state.busy) {
                                Icon(painterResource(R.drawable.ic_edit), contentDescription = stringResource(R.string.edit), tint = if (isDark) Color.White else Color.Black)
                            }
                            IconButton(onClick = { deletingId = collection.id }, enabled = !state.busy) {
                                Icon(painterResource(R.drawable.ic_block), contentDescription = stringResource(R.string.delete), tint = if (isDark) Color(0xFFEF5350) else Color(0xFFB3261E))
                            }
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            if (editMode) {
                Button(onClick = { editMode = false }, enabled = !state.busy) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.edit_collection), Modifier.alpha(0f).clearAndSetSemantics { })
                        Icon(painterResource(R.drawable.ic_done), contentDescription = stringResource(R.string.finish_editing_collections))
                    }
                }
            } else {
                Button(onClick = { editMode = true }, enabled = !state.busy) { Text(stringResource(R.string.edit_collection)) }
                Button(onClick = { editingId = 0; name = ""; viewModel.clearError(); dialogOpen = true }, enabled = !state.busy) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.create_collection))
                }
            }
        }
    }
    if (dialogOpen) {
        AlertDialog(
            onDismissRequest = { if (!state.busy) { dialogOpen = false; viewModel.clearError() } },
            title = { Text(stringResource(if (editingId == 0L) R.string.new_collection else R.string.edit_collection)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it; viewModel.clearError() }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.collection_name)) }, singleLine = true, isError = state.error != null, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done))
                    state.error?.let { error -> CollectionErrorText(error) }
                }
            },
            confirmButton = { TextButton(enabled = !state.busy, onClick = { viewModel.save(editingId.takeIf { it != 0L }, name) { dialogOpen = false } }) { Text(stringResource(R.string.save)) } },
            dismissButton = { TextButton(enabled = !state.busy, onClick = { dialogOpen = false; viewModel.clearError() }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (deletingId != 0L) {
        AlertDialog(
            onDismissRequest = { if (!state.busy) { deletingId = 0; viewModel.clearError() } },
            title = { Text(stringResource(R.string.delete_collection_title)) },
            text = { Column { Text(stringResource(R.string.delete_collection_confirmation)); if (state.error == CollectionError.OPERATION_FAILED) Text(stringResource(R.string.operation_failed), color = MaterialTheme.colorScheme.error) } },
            confirmButton = { TextButton(enabled = !state.busy, onClick = { viewModel.delete(deletingId) { deletingId = 0 } }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(enabled = !state.busy, onClick = { deletingId = 0; viewModel.clearError() }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun CollectionErrorText(error: CollectionError) {
    val message = when (error) {
        CollectionError.INVALID_NAME -> R.string.invalid_collection_name
        CollectionError.DUPLICATE_NAME -> R.string.duplicate_collection_name
        CollectionError.OPERATION_FAILED -> R.string.operation_failed
    }
    Text(stringResource(message), color = MaterialTheme.colorScheme.error)
}
