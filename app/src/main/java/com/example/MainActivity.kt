package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.GameRepository
import com.example.ui.GameScreen
import com.example.ui.GameViewModel
import com.example.ui.theme.EcoRecycleTheme

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoRecycleTheme {
                GameScreen(viewModel = gameViewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModel.saveCurrentStateToRoom()
    }
}
