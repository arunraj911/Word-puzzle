package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.PreferencesRepository
import com.example.data.PuzzleRepository
import com.example.data.WordGridDatabase
import com.example.ui.WordGridApp
import com.example.ui.WordGridViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = WordGridDatabase.getInstance(applicationContext)
        val puzzleRepository = PuzzleRepository(database.puzzleProgressDao())
        val preferencesRepository = PreferencesRepository(applicationContext)
        val factory = WordGridViewModel.Factory(puzzleRepository, preferencesRepository)
        val viewModel = ViewModelProvider(this, factory)[WordGridViewModel::class.java]

        setContent {
            WordGridApp(viewModel = viewModel)
        }
    }
}
