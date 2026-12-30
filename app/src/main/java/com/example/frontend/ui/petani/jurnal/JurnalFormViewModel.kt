package com.example.frontend.ui.petani.jurnal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.JurnalRequest
import com.example.frontend.data.remote.dto.LahanDto
import com.example.frontend.data.repository.JurnalRepository
import com.example.frontend.data.repository.LahanRepository
import com.example.frontend.util.ApiResult
import kotlinx.coroutines.launch

data class JurnalFormState(
    val pilihanLahan: List<LahanDto> = emptyList(),
    val lahan: LahanDto? = null,
    val tanggal: String = "",
    val judul: String = "",
    val catatan: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesan: String? = null,
    val memuat: Boolean = true,
    val errorMuat: String? = null,
    val menyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

/** id null untuk tambah. */
class JurnalFormViewModel(
    private val repository: JurnalRepository,
    private val lahanRepository: LahanRepository,
    private val id: Int?
) : ViewModel() {

    var state by mutableStateOf(JurnalFormState())
        private set

    val isUbah = id != null

    init {
        muat()
    }

    fun muat() {
        state = state.copy(memuat = true, errorMuat = null)
        viewModelScope.launch {
            val lahan = when (val hasil = lahanRepository.getList()) {
                is ApiResult.Success -> hasil.data
                is ApiResult.Error -> {
                    state = state.copy(memuat = false, errorMuat = hasil.message)
                    return@launch
                }
            }
            if (id == null) {
                state = state.copy(memuat = false, pilihanLahan = lahan)
                return@launch
            }
            state = when (val hasil = repository.getDetail(id)) {
                is ApiResult.Success -> state.copy(
                    memuat = false,
                    pilihanLahan = lahan,
                    lahan = lahan.find { it.id == hasil.data.idLahan },
                    tanggal = hasil.data.tanggal,
                    judul = hasil.data.judul,
                    catatan = hasil.data.catatan.orEmpty()
                )
                is ApiResult.Error -> state.copy(memuat = false, errorMuat = hasil.message)
            }
        }
    }

    fun pilihLahan(v: LahanDto?) {
        state = state.copy(lahan = v, errors = state.errors - "id_lahan")
    }

    fun ubahTanggal(v: String) {
        state = state.copy(tanggal = v, errors = state.errors - "tanggal")
    }

    fun ubahJudul(v: String) {
        state = state.copy(judul = v, errors = state.errors - "judul")
    }

    fun ubahCatatan(v: String) {
        state = state.copy(catatan = v, errors = state.errors - "catatan")
    }

    /** REQ-39 dan REQ-42. */
    fun simpan() {
        if (state.menyimpan) return

        val tanggal = state.tanggal
        val judul = state.judul.trim()
        val idLahan = state.lahan?.id

        val errors = buildMap {
            if (tanggal.isEmpty()) put("tanggal", "Tanggal wajib diisi")
            if (judul.isEmpty()) put("judul", "Judul kegiatan wajib diisi")
            else if (judul.length > 150) put("judul", "Judul kegiatan maksimal 150 karakter")
        }
        if (errors.isNotEmpty()) {
            state = state.copy(errors = errors)
            return
        }

        val request = JurnalRequest(idLahan, tanggal, judul, state.catatan.trim().ifEmpty { null })
        state = state.copy(menyimpan = true, pesan = null)
        viewModelScope.launch {
            val hasil = if (id == null) repository.create(request)
            else repository.update(id, request)

            state = when (hasil) {
                is ApiResult.Success -> state.copy(pesanBerhasil = hasil.message)
                is ApiResult.Error -> {
                    // Server menolak lahan dengan 403/404; tampilkan pada kolom lahan (REQ-39)
                    val lahanDitolak = idLahan != null &&
                            (hasil.httpCode == 403 ||
                                    (hasil.httpCode == 404 && hasil.message.startsWith("Lahan")))
                    val perKolom = if (lahanDitolak) {
                        mapOf("id_lahan" to "Lahan tidak valid. Pilih lahan milik Anda.")
                    } else {
                        hasil.fieldErrors
                    }
                    state.copy(
                        menyimpan = false,
                        errors = perKolom,
                        pesan = if (perKolom.isEmpty()) hasil.message else null
                    )
                }
            }
        }
    }
}