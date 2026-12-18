package com.albertomrmekko.pinax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import com.albertomrmekko.pinax.collections.CollectionsScreen
import com.albertomrmekko.pinax.collections.CollectionsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as PinaxApplication).container.repository
        val viewModel = ViewModelProvider(this, CollectionsViewModel.Factory(repository))[CollectionsViewModel::class.java]
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface { CollectionsScreen(viewModel) }
            }
        }
    }
}
