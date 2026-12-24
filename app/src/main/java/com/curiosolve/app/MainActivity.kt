package com.curiosolve.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.curiosolve.app.ui.CurioSolveRoot
import com.curiosolve.app.ui.CurioSolveViewModel
import com.curiosolve.app.ui.theme.CurioSolveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as CurioSolveApp).repository

        setContent {
            CurioSolveTheme {
                val viewModel: CurioSolveViewModel = viewModel(
                    factory = CurioSolveViewModel.Factory(repository)
                )
                CurioSolveRoot(viewModel = viewModel)
            }
        }
    }
}
