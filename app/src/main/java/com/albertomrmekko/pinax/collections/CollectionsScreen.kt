package com.albertomrmekko.pinax.collections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.albertomrmekko.pinax.R
import com.albertomrmekko.pinax.data.CollectionEntity

@Composable
internal fun CollectionsScreen(viewModel: CollectionsViewModel) {
    val state by viewModel.state.collectAsState()
    val backStack = rememberSaveable { mutableStateListOf("collections") }
    var editingId by rememberSaveable { mutableLongStateOf(0L) }
    var editingName by rememberSaveable { mutableStateOf("") }
    var deletingId by rememberSaveable { mutableLongStateOf(0L) }

    fun back() {
        if (state.busy) return
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        viewModel.clearError()
    }
    NavDisplay(
        backStack = backStack,
        onBack = { back() },
        entryProvider = { key ->
            NavEntry(key) {
                if (key == "collections") {
                    CollectionsList(
                        state = state,
                        onCreate = { editingId = 0; editingName = ""; viewModel.clearError(); backStack.add("form") },
                        onEdit = { editingId = it.id; editingName = it.name; viewModel.clearError(); backStack.add("form") },
                        onDelete = { deletingId = it.id },
                        onRetry = viewModel::refresh,
                    )
                } else {
                    CollectionForm(
                        initialName = editingName,
                        editing = editingId != 0L,
                        state = state,
                        onBack = { back() },
                        onNameChange = viewModel::clearError,
                        onSave = { name -> viewModel.save(editingId.takeIf { it != 0L }, name) { back() } },
                    )
                }
            }
        },
    )
    if (deletingId != 0L) {
        AlertDialog(
            onDismissRequest = { if (!state.busy) deletingId = 0 },
            title = { Text(stringResource(R.string.delete_collection_title)) },
            text = { Column { Text(stringResource(R.string.delete_collection_confirmation)); if (state.error == CollectionError.OPERATION_FAILED) Text(stringResource(R.string.operation_failed), color = MaterialTheme.colorScheme.error) } },
            confirmButton = { TextButton(enabled = !state.busy, onClick = { viewModel.delete(deletingId) { deletingId = 0 } }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(enabled = !state.busy, onClick = { deletingId = 0; viewModel.clearError() }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun CollectionsList(state: CollectionsState, onCreate: () -> Unit, onEdit: (CollectionEntity) -> Unit, onDelete: (CollectionEntity) -> Unit, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.collections_title), style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onCreate, enabled = !state.busy) { Text(stringResource(R.string.create_collection)) }
        if (state.loading) CircularProgressIndicator()
        else if (state.error == CollectionError.OPERATION_FAILED) {
            Text(stringResource(R.string.operation_failed), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        } else if (state.collections.isEmpty()) Text(stringResource(R.string.empty_collections))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.collections, key = { it.id }) { collection ->
                Column(Modifier.fillMaxWidth()) {
                    Text(collection.name, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onEdit(collection) }, enabled = !state.busy) { Text(stringResource(R.string.edit)) }
                        TextButton(onClick = { onDelete(collection) }, enabled = !state.busy) { Text(stringResource(R.string.delete)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionForm(initialName: String, editing: Boolean, state: CollectionsState, onBack: () -> Unit, onNameChange: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack, enabled = !state.busy) { Text(stringResource(R.string.back)) }
        Text(stringResource(if (editing) R.string.edit_collection else R.string.create_collection), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; onNameChange() },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.collection_name)) },
            singleLine = true,
            isError = state.error != null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
        state.error?.let { error ->
            val message = when (error) {
                CollectionError.INVALID_NAME -> R.string.invalid_collection_name
                CollectionError.DUPLICATE_NAME -> R.string.duplicate_collection_name
                CollectionError.OPERATION_FAILED -> R.string.operation_failed
            }
            Text(stringResource(message), color = MaterialTheme.colorScheme.error)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = !state.busy, onClick = { onSave(name) }) { Text(stringResource(R.string.save)) }
            OutlinedButton(enabled = !state.busy, onClick = onBack) { Text(stringResource(R.string.cancel)) }
        }
    }
}
