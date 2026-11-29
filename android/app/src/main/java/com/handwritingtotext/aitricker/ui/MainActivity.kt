package com.handwritingtotext.aitricker.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.handwritingtotext.aitricker.HandwritingApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as HandwritingApp).container

        setContent {
            MaterialTheme {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            HomeViewModel(container.scanRepository)
                        }
                    },
                )
                val state = homeViewModel.state.collectAsStateWithLifecycle()

                HomeScreen(
                    state = state.value,
                    onPickImage = homeViewModel::recognize,
                    onRefreshStatus = homeViewModel::refreshStatus,
                    onDismissError = homeViewModel::dismissError,
                )
            }
        }
    }
}
