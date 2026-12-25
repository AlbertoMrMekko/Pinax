package com.albertomrmekko.pinax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import com.albertomrmekko.pinax.collections.CollectionsScreen
import com.albertomrmekko.pinax.collections.CollectionsViewModel
import com.albertomrmekko.pinax.tags.TagTypesViewModel
import com.albertomrmekko.pinax.tags.PinaxNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PinaxApplication).container
        val viewModel = ViewModelProvider(this, CollectionsViewModel.Factory(container.repository))[CollectionsViewModel::class.java]
        val themeViewModel = ViewModelProvider(this, ThemeViewModel.Factory(container.themeRepository))[ThemeViewModel::class.java]
        val tagTypesViewModel = ViewModelProvider(this, TagTypesViewModel.Factory(container.repository))[TagTypesViewModel::class.java]
        val exportViewModel = ViewModelProvider(this, ExportViewModel.Factory(container.backupExporter))[ExportViewModel::class.java]
        setContent {
            val isDark by themeViewModel.isDark.collectAsState()
            val exportState by exportViewModel.state.collectAsState()
            val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
                exportViewModel.destinationSelected(uri)
            }
            LaunchedEffect(exportState.phase) {
                if (exportState.phase == ExportPhase.READY) {
                    exportViewModel.beginChoosing()?.let { filename ->
                        try { documentPicker.launch(filename) }
                        catch (_: Exception) { exportViewModel.pickerFailed() }
                    }
                }
            }
            MaterialTheme(colorScheme = if (isDark) darkColorScheme() else lightColorScheme()) {
                Surface {
                    PinaxNavigation(viewModel, tagTypesViewModel, isDark, exportViewModel::prepare, exportState.phase == ExportPhase.IDLE) { themeViewModel.setDark(it) }
                    exportState.notice?.let { notice ->
                        AlertDialog(
                            onDismissRequest = exportViewModel::dismissNotice,
                            title = { Text(stringResource(R.string.export_result_title)) },
                            text = { Text(stringResource(if (notice == ExportNotice.SUCCESS) R.string.export_success else R.string.export_failed)) },
                            confirmButton = { TextButton(onClick = exportViewModel::dismissNotice) { Text(stringResource(R.string.accept)) } },
                        )
                    }
                }
            }
        }
    }
}
