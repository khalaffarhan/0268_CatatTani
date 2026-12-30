package com.example.frontend.ui.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.frontend.ui.components.LoadingView

@Composable
fun SplashScreen(viewModel: SplashViewModel, onSelesai: (String?) -> Unit) {
    val state = viewModel.state

    LaunchedEffect(state.selesai) {
        if (state.selesai) onSelesai(state.role)
    }
    LoadingView()
}