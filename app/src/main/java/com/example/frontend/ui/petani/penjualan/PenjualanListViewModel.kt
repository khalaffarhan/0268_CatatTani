package com.example.frontend.ui.petani.penjualan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.PenjualanDto
import com.example.frontend.data.remote.dto.PanenDto
import com.example.frontend.data.repository.PenjualanRepository
import com.example.frontend.data.repository.PanenRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PenjualanListState(
    val search: String = "",
    val tanggalDari: String = "",
    val tanggalSampai: String = "",
    val pilihanPanen: List<PanenDto> = emptyList(),
    val panen: PanenDto? = null,
    val errorPanen: String? = null,
    val loading: Boolean = true,
    val daftar: List<PenjualanDto> = emptyList(),
    val error: String? = null
)

class PenjualanListViewModel(
    private val repository: PenjualanRepository,
    private val panenRepository: PanenRepository
) : ViewModel() {

    var state by mutableStateOf(PenjualanListState())
        private set

    private var job: Job? = null

    fun cari(kata: String) {
        state = state.copy(search = kata)
        muat(jeda = 300)
    }

    /** Rentang tanggal (REQ-34). */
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

    /** Hasil panen yang dijual, dipilih sebelum menekan Tambah Penjualan (AD-14). */
    fun pilihPanen(v: PanenDto?) {
        state = state.copy(panen = v, errorPanen = null)
    }

    /** Mengembalikan id panen terpilih, atau null beserta pesan jika belum dipilih. */
    fun panenUntukTambah(): Int? {
        val id = state.panen?.id
        if (id == null) {
            state = state.copy(
                errorPanen = if (state.pilihanPanen.isEmpty()) {
                    "Belum ada panen. Tambahkan panen terlebih dahulu."
                } else {
                    "Pilih hasil panen yang dijual terlebih dahulu"
                }
            )
        }
        return id
    }

    fun muatPilihanPanen() {
        viewModelScope.launch {
            when (val hasil = panenRepository.getList()) {
                is ApiResult.Success -> state = state.copy(
                    pilihanPanen = hasil.data,
                    panen = hasil.data.find { it.id == state.panen?.id }
                )
                is ApiResult.Error -> state = state.copy(errorPanen = hasil.message)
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