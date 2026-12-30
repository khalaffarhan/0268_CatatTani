package com.example.frontend.ui.petani.tanaman

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.LahanDto
import com.example.frontend.data.remote.dto.TanamanCreateRequest
import com.example.frontend.data.remote.dto.TanamanUpdateRequest
import com.example.frontend.data.repository.LahanRepository
import com.example.frontend.data.repository.TanamanRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.launch

data class TanamanFormState(
    val pilihanLahan: List<LahanDto> = emptyList(),
    val lahan: LahanDto? = null,
    val namaLahan: String = "",
    val nama: String = "",
    val tanggalTanam: String = "",
    val estimasiPanen: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesan: String? = null,
    val memuat: Boolean = true,
    val errorMuat: String? = null,
    val menyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

/** id null untuk tambah. idLahanAwal berasal dari filter lahan pada daftar. */
class TanamanFormViewModel(
    private val repository: TanamanRepository,
    private val lahanRepository: LahanRepository,
    private val id: Int?,
    private val idLahanAwal: Int?
) : ViewModel() {

    var state by mutableStateOf(TanamanFormState())
        private set

    val isUbah = id != null

    init {
        muat()
    }

    fun muat() {
        state = state.copy(memuat = true, errorMuat = null)
        viewModelScope.launch {
            state = if (id == null) muatPilihanLahan() else muatTanaman(id)
        }
    }

    private suspend fun muatPilihanLahan(): TanamanFormState =
        when (val hasil = lahanRepository.getList()) {
            is ApiResult.Success -> state.copy(
                memuat = false,
                pilihanLahan = hasil.data,
                lahan = hasil.data.find { it.id == idLahanAwal }
            )
            is ApiResult.Error -> state.copy(memuat = false, errorMuat = hasil.message)
        }

    private suspend fun muatTanaman(idTanaman: Int): TanamanFormState =
        when (val hasil = repository.getDetail(idTanaman)) {
            is ApiResult.Success -> state.copy(
                memuat = false,
                namaLahan = hasil.data.namaLahan,
                nama = hasil.data.namaTanaman,
                tanggalTanam = hasil.data.tanggalTanam,
                estimasiPanen = hasil.data.estimasiPanen
            )
            is ApiResult.Error -> state.copy(memuat = false, errorMuat = hasil.message)
        }

    fun pilihLahan(v: LahanDto?) {
        state = state.copy(lahan = v, errors = state.errors - "id_lahan")
    }

    fun ubahNama(v: String) {
        state = state.copy(nama = v, errors = state.errors - "nama_tanaman")
    }

    fun ubahTanggalTanam(v: String) {
        state = state.copy(tanggalTanam = v, errors = state.errors - "tanggal_tanam")
    }

    fun ubahEstimasi(v: String) {
        state = state.copy(estimasiPanen = v, errors = state.errors - "estimasi_panen")
    }

    /** REQ-21 dan REQ-24. */
    fun simpan() {
        if (state.menyimpan) return

        val nama = state.nama.trim()
        val tanam = state.tanggalTanam
        val estimasi = state.estimasiPanen
        val idLahan = state.lahan?.id

        val errors = buildMap {
            if (!isUbah && idLahan == null) put("id_lahan", "Lahan wajib dipilih")
            if (nama.isEmpty()) put("nama_tanaman", "Nama tanaman wajib diisi")
            else if (nama.length > 100) put("nama_tanaman", "Nama tanaman maksimal 100 karakter")
            if (tanam.isEmpty()) put("tanggal_tanam", "Tanggal tanam wajib diisi")
            if (estimasi.isEmpty()) put("estimasi_panen", "Estimasi panen wajib diisi")
            else if (tanam.isNotEmpty() && estimasi < tanam) {
                put("estimasi_panen", "Estimasi panen tidak boleh sebelum tanggal tanam")
            }
        }
        if (errors.isNotEmpty()) {
            state = state.copy(errors = errors)
            return
        }

        state = state.copy(menyimpan = true, pesan = null)
        viewModelScope.launch {
            val hasil = if (id == null) {
                repository.create(
                    TanamanCreateRequest(checkNotNull(idLahan), nama, tanam, estimasi)
                )
            } else {
                repository.update(id, TanamanUpdateRequest(nama, tanam, estimasi))
            }

            state = when (hasil) {
                is ApiResult.Success -> state.copy(pesanBerhasil = hasil.message)
                is ApiResult.Error -> state.copy(
                    menyimpan = false,
                    errors = hasil.fieldErrors,
                    pesan = if (hasil.fieldErrors.isEmpty()) hasil.message else null
                )
            }
        }
    }
}