package com.example.frontend.ui.petani.tanaman

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.LahanDto
import com.example.frontend.data.remote.dto.TanamanDto
import com.example.frontend.data.repository.LahanRepository
import com.example.frontend.data.repository.TanamanRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class TanamanListState(
    val search: String = "",
    val pilihanLahan: List<LahanDto> = emptyList(),
    val lahan: LahanDto? = null,
    val loading: Boolean = true,
    val daftar: List<TanamanDto> = emptyList(),
    val error: String? = null
)

class TanamanListViewModel(
    private val repository: TanamanRepository,
    private val lahanRepository: LahanRepository
) : ViewModel() {

    var state by mutableStateOf(TanamanListState())
        private set

    private var job: Job? = null

    fun cari(kata: String) {
        state = state.copy(search = kata)
        muat(jeda = 300)
    }

    /** Filter berdasarkan lahan (REQ-22). Null berarti semua lahan. */
    fun filterLahan(lahan: LahanDto?) {
        state = state.copy(lahan = lahan)
        muat()
    }

    fun muatPilihanLahan() {
        viewModelScope.launch {
            val hasil = lahanRepository.getList()
            if (hasil is ApiResult.Success) state = state.copy(pilihanLahan = hasil.data)
        }
    }

    fun muat(jeda: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            state = state.copy(loading = true, error = null)
            state = when (val hasil = repository.getList(state.search, state.lahan?.id)) {
                is ApiResult.Success -> state.copy(loading = false, daftar = hasil.data)
                is ApiResult.Error -> state.copy(loading = false, error = hasil.message)
            }
        }
    }
}