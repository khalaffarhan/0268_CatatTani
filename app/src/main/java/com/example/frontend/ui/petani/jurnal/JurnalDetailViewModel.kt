package com.example.frontend.ui.petani.jurnal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.JurnalDto
import com.example.frontend.data.repository.JurnalRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.launch

data class JurnalDetailState(
    val loading: Boolean = true,
    val jurnal: JurnalDto? = null,
    val error: String? = null,
    val menghapus: Boolean = false,
    val pesanHapus: String? = null,
    val pesanTerhapus: String? = null
)

class JurnalDetailViewModel(
    private val repository: JurnalRepository,
    private val id: Int
) : ViewModel() {

    var state by mutableStateOf(JurnalDetailState())
        private set

    fun muat() {
        viewModelScope.launch {
            state = state.copy(loading = true, error = null)
            state = when (val hasil = repository.getDetail(id)) {
                is ApiResult.Success -> state.copy(loading = false, jurnal = hasil.data)
                is ApiResult.Error -> state.copy(loading = false, error = hasil.message)
            }
        }
    }

    /** REQ-43: dipanggil setelah dialog konfirmasi disetujui. */
    fun hapus() {
        if (state.menghapus) return
        state = state.copy(menghapus = true, pesanHapus = null)
        viewModelScope.launch {
            state = when (val hasil = repository.delete(id)) {
                is ApiResult.Success -> state.copy(pesanTerhapus = hasil.message)
                is ApiResult.Error -> state.copy(menghapus = false, pesanHapus = hasil.message)
            }
        }
    }
}