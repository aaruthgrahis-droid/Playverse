package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PlayVerseApp
import com.example.ui.SportsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge layout for immersive fullscreen sports app feel
        enableEdgeToEdge()
        
        setContent {
            // Instantiate central state controller (ViewModel)
            val viewModel: SportsViewModel = viewModel()
            
            // Launch main app navigation container
            PlayVerseApp(viewModel = viewModel)
        }
    }
}
