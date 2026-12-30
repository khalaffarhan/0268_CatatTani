package com.example.frontend.ui.petani.jurnal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.JurnalDto
import com.example.frontend.data.repository.JurnalRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class JurnalListState(
    val search: String = "",
    val tanggal: String = "",
    val loading: Boolean = true,
    val daftar: List<JurnalDto> = emptyList(),
    val error: String? = null
)

class JurnalListViewModel(private val repository: JurnalRepository) : ViewModel() {

    var state by mutableStateOf(JurnalListState())
        private set

    private var job: Job? = null

    /** Kata kunci dicari pada judul dan catatan (REQ-40). */
    fun cari(kata: String) {
        state = state.copy(search = kata)
        muat(jeda = 300)
    }

    /** String kosong berarti semua tanggal. */
    fun filterTanggal(v: String) {
        state = state.copy(tanggal = v)
        muat()
    }

    fun muat(jeda: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            state = state.copy(loading = true, error = null)
            val hasil = repository.getList(state.search, state.tanggal.ifEmpty { null })
            state = when (hasil) {
                is ApiResult.Success -> state.copy(loading = false, daftar = hasil.data)
                is ApiResult.Error -> state.copy(loading = false, error = hasil.message)
            }
        }
    }
}