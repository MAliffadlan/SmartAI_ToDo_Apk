package com.example.tes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.tes.ai.TaskAiRepository
import com.example.tes.data.AppDatabase
import com.example.tes.ui.TaskScreen
import com.example.tes.ui.TaskViewModel
import com.example.tes.ui.TaskViewModelFactory
import com.example.tes.ui.theme.TesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // --- SETUP ---
        // TODO: Ganti dengan API Key Gemini kamu!
        // Kamu bisa dapatkan di https://aistudio.google.com/
        val apiKey = "YOUR_GEMINI_API_KEY_HERE"
        
        val database = AppDatabase.getDatabase(this)
        val aiRepository = TaskAiRepository(apiKey)
        val viewModelFactory = TaskViewModelFactory(database.taskDao(), aiRepository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[TaskViewModel::class.java]
        // -------------

        enableEdgeToEdge()
        setContent {
            TesTheme {
                TaskScreen(viewModel = viewModel)
            }
        }
    }
}
