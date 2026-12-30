package com.example.frontend.ui.penyuluh.binaan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.PetaniBinaanDto
import com.example.frontend.data.repository.PenyuluhRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PetaniBinaanState(
    val search: String = "",
    val loading: Boolean = true,
    val daftar: List<PetaniBinaanDto> = emptyList(),
    val error: String? = null
)

class PetaniBinaanViewModel(private val repository: PenyuluhRepository) : ViewModel() {

    var state by mutableStateOf(PetaniBinaanState())
        private set

    private var job: Job? = null

    /** Pencarian berdasarkan nama Petani (REQ-49). */
    fun cari(kata: String) {
        state = state.copy(search = kata)
        muat(jeda = 300)
    }

    fun muat(jeda: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            state = state.copy(loading = true, error = null)
            state = when (val hasil = repository.getPetaniBinaan(state.search)) {
                is ApiResult.Success -> state.copy(loading = false, daftar = hasil.data)
                is ApiResult.Error -> state.copy(loading = false, error = hasil.message)
            }
        }
    }
}