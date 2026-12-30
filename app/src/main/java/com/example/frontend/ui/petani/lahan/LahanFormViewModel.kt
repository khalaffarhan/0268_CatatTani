package com.example.frontend.ui.petani.lahan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.LahanRequest
import com.example.frontend.data.repository.LahanRepository
import com.example.frontend.util.ApiResult
import com.example.frontend.util.FormatUtils
import kotlinx.coroutines.launch

data class LahanFormState(
    val nama: String = "",
    val luas: String = "",
    val lokasi: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesan: String? = null,
    val memuat: Boolean = false,
    val errorMuat: String? = null,
    val menyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

/** id bernilai null untuk tambah lahan, terisi untuk ubah lahan. */
class LahanFormViewModel(
    private val repository: LahanRepository,
    private val id: Int?
) : ViewModel() {

    var state by mutableStateOf(LahanFormState())
        private set

    val isUbah = id != null

    init {
        muat()
    }

    fun muat() {
        val idLahan = id ?: return
        state = state.copy(memuat = true, errorMuat = null)
        viewModelScope.launch {
            state = when (val hasil = repository.getDetail(idLahan)) {
                is ApiResult.Success -> state.copy(
                    memuat = false,
                    nama = hasil.data.namaLahan,
                    luas = FormatUtils.angkaUntukInput(hasil.data.luasHa),
                    lokasi = hasil.data.lokasi
                )
                is ApiResult.Error -> state.copy(memuat = false, errorMuat = hasil.message)
            }
        }
    }

    fun ubahNama(v: String) {
        state = state.copy(nama = v, errors = state.errors - "nama_lahan")
    }

    fun ubahLuas(v: String) {
        state = state.copy(luas = v, errors = state.errors - "luas_ha")
    }

    fun ubahLokasi(v: String) {
        state = state.copy(lokasi = v, errors = state.errors - "lokasi")
    }

    /** REQ-15 dan REQ-18. */
    fun simpan() {
        if (state.menyimpan) return

        val nama = state.nama.trim()
        val lokasi = state.lokasi.trim()
        val luas = FormatUtils.parseAngka(state.luas)

        val errors = buildMap {
            if (nama.isEmpty()) put("nama_lahan", "Nama lahan wajib diisi")
            else if (nama.length > 100) put("nama_lahan", "Nama lahan maksimal 100 karakter")

            if (state.luas.isBlank()) put("luas_ha", "Luas lahan wajib diisi")
            else if (luas == null) put("luas_ha", "Isi angka saja, contoh: 1,5")
            else if (luas <= 0) put("luas_ha", "Luas lahan harus lebih dari 0")
            else if (luas > 99999999.99) put("luas_ha", "Luas lahan terlalu besar")

            if (lokasi.isEmpty()) put("lokasi", "Lokasi wajib diisi")
            else if (lokasi.length > 255) put("lokasi", "Lokasi maksimal 255 karakter")
        }
        if (errors.isNotEmpty() || luas == null) {
            state = state.copy(errors = errors)
            return
        }

        state = state.copy(menyimpan = true, pesan = null)
        viewModelScope.launch {
            val request = LahanRequest(nama, luas, lokasi)
            val hasil =
                if (id == null) repository.create(request) else repository.update(id, request)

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