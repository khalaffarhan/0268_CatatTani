package com.example.frontend.ui.splash

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class SplashState(val selesai: Boolean = false, val role: String? = null)

/** Memeriksa token tersimpan saat aplikasi dibuka (REQ-8). */
class SplashViewModel(private val repository: AuthRepository) : ViewModel() {

    var state by mutableStateOf(SplashState())
        private set

    init {
        viewModelScope.launch {
            state = SplashState(selesai = true, role = repository.checkSession())
        }
    }
}