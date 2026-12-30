package com.example.frontend.ui.petani.lahan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.LahanDto
import com.example.frontend.data.repository.LahanRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class LahanListState(
    val search: String = "",
    val loading: Boolean = true,
    val daftar: List<LahanDto> = emptyList(),
    val error: String? = null
)

class LahanListViewModel(private val repository: LahanRepository) : ViewModel() {

    var state by mutableStateOf(LahanListState())
        private set

    private var job: Job? = null

    fun cari(kata: String) {
        state = state.copy(search = kata)
        muat(jeda = 300)
    }

    fun muat(jeda: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            state = state.copy(loading = true, error = null)
            state = when (val hasil = repository.getList(state.search)) {
                is ApiResult.Success -> state.copy(loading = false, daftar = hasil.data)
                is ApiResult.Error -> state.copy(loading = false, error = hasil.message)
            }
        }
    }
}