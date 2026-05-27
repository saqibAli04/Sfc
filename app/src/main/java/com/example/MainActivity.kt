package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.WorldCupRepository
import com.example.ui.screens.MainDashboard
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.WorldCupViewModel
import com.example.ui.viewmodel.WorldCupViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge support for a beautiful full screen presentation
        enableEdgeToEdge()
        
        // Initialize Room Database, DAO and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = WorldCupRepository(database.worldCupDao)
        val viewModel = ViewModelProvider(this, WorldCupViewModelFactory(repository))[WorldCupViewModel::class.java]
        
        setContent {
            MyApplicationTheme {
                MainDashboard(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
