package com.example.frontend.ui.profil

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.repository.AuthRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.launch

data class ProfilState(val loading: Boolean = false, val pesan: String? = null)

class ProfilViewModel(private val repository: AuthRepository) : ViewModel() {

    var state by mutableStateOf(ProfilState())
        private set

    /** REQ-12. Perpindahan ke Login diatur oleh AppNavGraph. */
    fun logout() {
        if (state.loading) return
        state = ProfilState(loading = true)
        viewModelScope.launch {
            val hasil = repository.logout()
            if (hasil is ApiResult.Error) state = ProfilState(pesan = hasil.message)
        }
    }
}