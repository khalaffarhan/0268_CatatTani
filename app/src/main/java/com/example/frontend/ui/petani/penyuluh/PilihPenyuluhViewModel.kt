package com.example.frontend.ui.petani.penyuluh

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.PenyuluhDto
import com.example.frontend.data.repository.PenyuluhRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.launch

data class PilihPenyuluhState(
    val loading: Boolean = true,
    val daftar: List<PenyuluhDto> = emptyList(),
    val idTerpilih: Int? = null,
    val error: String? = null,
    val menyimpan: Boolean = false,
    val pesanValidasi: String? = null,
    val pesanBerhasil: String? = null
) {
    /** Penyuluh pendamping yang tersimpan saat ini. */
    val pendamping: PenyuluhDto?
        get() = daftar.find { it.dipilih }
}

class PilihPenyuluhViewModel(private val repository: PenyuluhRepository) : ViewModel() {

    var state by mutableStateOf(PilihPenyuluhState())
        private set

    init {
        muat()
    }

    /** REQ-45: mengambil daftar akun dengan role Penyuluh. */
    fun muat() {
        state = state.copy(loading = true, error = null)
        viewModelScope.launch {
            state = when (val hasil = repository.getPenyuluh()) {
                is ApiResult.Success -> state.copy(
                    loading = false,
                    daftar = hasil.data,
                    idTerpilih = hasil.data.find { it.dipilih }?.id
                )
                is ApiResult.Error -> state.copy(loading = false, error = hasil.message)
            }
        }
    }

    fun pilih(id: Int) {
        state = state.copy(idTerpilih = id, pesanValidasi = null)
    }

    /** REQ-46 dan REQ-47: hanya satu Penyuluh yang bisa dipilih. */
    fun simpan() {
        if (state.menyimpan) return

        val id = state.idTerpilih
        if (id == null) {
            state = state.copy(pesanValidasi = "Pilih satu Penyuluh terlebih dahulu")
            return
        }

        state = state.copy(menyimpan = true, pesanValidasi = null)
        viewModelScope.launch {
            state = when (val hasil = repository.pilihPenyuluh(id)) {
                // Respons simpan tidak berisi "dipilih", jadi ditandai dari id yang dikirim
                is ApiResult.Success -> state.copy(
                    menyimpan = false,
                    daftar = state.daftar.map { it.copy(dipilih = it.id == id) },
                    pesanBerhasil = hasil.message
                )
                is ApiResult.Error -> state.copy(
                    menyimpan = false,
                    pesanValidasi = hasil.fieldErrors["id_penyuluh"] ?: hasil.message
                )
            }
        }
    }

    fun pesanSudahTampil() {
        state = state.copy(pesanBerhasil = null)
    }
}