package com.example.frontend.ui.petani.panen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.PanenDto
import com.example.frontend.data.remote.dto.TanamanDto
import com.example.frontend.data.repository.PanenRepository
import com.example.frontend.data.repository.TanamanRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PanenListState(
    val search: String = "",
    val tanggalDari: String = "",
    val tanggalSampai: String = "",
    val pilihanTanaman: List<TanamanDto> = emptyList(),
    val tanaman: TanamanDto? = null,
    val errorTanaman: String? = null,
    val loading: Boolean = true,
    val daftar: List<PanenDto> = emptyList(),
    val error: String? = null
)

class PanenListViewModel(
    private val repository: PanenRepository,
    private val tanamanRepository: TanamanRepository
) : ViewModel() {

    var state by mutableStateOf(PanenListState())
        private set

    private var job: Job? = null

    fun cari(kata: String) {
        state = state.copy(search = kata)
        muat(jeda = 300)
    }

    /** Rentang tanggal (REQ-28). */
    fun ubahTanggalDari(v: String) {
        state = state.copy(tanggalDari = v)
        muat()
    }

    fun ubahTanggalSampai(v: String) {
        state = state.copy(tanggalSampai = v)
        muat()
    }

    fun hapusRentang() {
        state = state.copy(tanggalDari = "", tanggalSampai = "")
        muat()
    }

    /** Tanaman yang dipanen, dipilih sebelum menekan Tambah Panen (AD-11). */
    fun pilihTanaman(v: TanamanDto?) {
        state = state.copy(tanaman = v, errorTanaman = null)
    }

    /** Mengembalikan id tanaman terpilih, atau null beserta pesan jika belum dipilih. */
    fun tanamanUntukTambah(): Int? {
        val id = state.tanaman?.id
        if (id == null) {
            state = state.copy(
                errorTanaman = if (state.pilihanTanaman.isEmpty()) {
                    "Belum ada tanaman. Tambahkan tanaman terlebih dahulu."
                } else {
                    "Pilih tanaman yang dipanen terlebih dahulu"
                }
            )
        }
        return id
    }

    fun muatPilihanTanaman() {
        viewModelScope.launch {
            when (val hasil = tanamanRepository.getList()) {
                is ApiResult.Success -> state = state.copy(
                    pilihanTanaman = hasil.data,
                    tanaman = hasil.data.find { it.id == state.tanaman?.id }
                )
                is ApiResult.Error -> state = state.copy(errorTanaman = hasil.message)
            }
        }
    }

    fun muat(jeda: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            state = state.copy(loading = true, error = null)
            val hasil = repository.getList(
                search = state.search,
                tanggalDari = state.tanggalDari.ifEmpty { null },
                tanggalSampai = state.tanggalSampai.ifEmpty { null }
            )
            state = when (hasil) {
                is ApiResult.Success -> state.copy(loading = false, daftar = hasil.data)
                is ApiResult.Error -> state.copy(loading = false, error = hasil.message)
            }
        }
    }
}