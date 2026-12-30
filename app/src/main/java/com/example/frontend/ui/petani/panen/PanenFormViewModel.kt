package com.example.frontend.ui.petani.panen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.PanenCreateRequest
import com.example.frontend.data.remote.dto.PanenUpdateRequest
import com.example.frontend.data.remote.dto.TanamanDto
import com.example.frontend.data.repository.PanenRepository
import com.example.frontend.data.repository.TanamanRepository
import com.example.frontend.util.ApiResult
import com.example.frontend.util.FormatUtils
import kotlinx.coroutines.launch

data class PanenFormState(
    val pilihanTanaman: List<TanamanDto> = emptyList(),
    val tanaman: TanamanDto? = null,
    val namaTanaman: String = "",
    val tanggalPanen: String = "",
    val jumlah: String = "",
    val catatan: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesan: String? = null,
    val memuat: Boolean = true,
    val errorMuat: String? = null,
    val menyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

/** id null untuk tambah. idTanamanAwal berasal dari tanaman yang dipilih pada daftar. */
class PanenFormViewModel(
    private val repository: PanenRepository,
    private val tanamanRepository: TanamanRepository,
    private val id: Int?,
    private val idTanamanAwal: Int?
) : ViewModel() {

    var state by mutableStateOf(PanenFormState())
        private set

    val isUbah = id != null

    init {
        muat()
    }

    fun muat() {
        state = state.copy(memuat = true, errorMuat = null)
        viewModelScope.launch {
            state = if (id == null) muatPilihanTanaman() else muatPanen(id)
        }
    }

    private suspend fun muatPilihanTanaman(): PanenFormState =
        when (val hasil = tanamanRepository.getList()) {
            is ApiResult.Success -> state.copy(
                memuat = false,
                pilihanTanaman = hasil.data,
                tanaman = hasil.data.find { it.id == idTanamanAwal }
            )
            is ApiResult.Error -> state.copy(memuat = false, errorMuat = hasil.message)
        }

    private suspend fun muatPanen(idPanen: Int): PanenFormState =
        when (val hasil = repository.getDetail(idPanen)) {
            is ApiResult.Success -> state.copy(
                memuat = false,
                namaTanaman = hasil.data.namaTanaman,
                tanggalPanen = hasil.data.tanggalPanen,
                jumlah = FormatUtils.angkaUntukInput(hasil.data.jumlahKg),
                catatan = hasil.data.catatan.orEmpty()
            )
            is ApiResult.Error -> state.copy(memuat = false, errorMuat = hasil.message)
        }

    fun pilihTanaman(v: TanamanDto?) {
        state = state.copy(tanaman = v, errors = state.errors - "id_tanaman" - "tanggal_panen")
    }

    fun ubahTanggal(v: String) {
        state = state.copy(tanggalPanen = v, errors = state.errors - "tanggal_panen")
    }

    fun ubahJumlah(v: String) {
        state = state.copy(jumlah = v, errors = state.errors - "jumlah_kg")
    }

    fun ubahCatatan(v: String) {
        state = state.copy(catatan = v, errors = state.errors - "catatan")
    }

    /**
     * REQ-27 dan REQ-30. Saat ubah, pemeriksaan tanggal tanam dan jumlah yang
     * sudah terjual dilakukan server, lalu pesannya tampil pada kolom terkait.
     */
    fun simpan() {
        if (state.menyimpan) return

        val tanaman = state.tanaman
        val tanggal = state.tanggalPanen
        val jumlah = FormatUtils.parseAngka(state.jumlah)
        val catatan = state.catatan.trim().ifEmpty { null }

        val errors = buildMap {
            if (!isUbah && tanaman == null) put("id_tanaman", "Tanaman wajib dipilih")
            if (tanggal.isEmpty()) put("tanggal_panen", "Tanggal panen wajib diisi")
            else if (!isUbah && tanaman != null && tanggal < tanaman.tanggalTanam) {
                put("tanggal_panen", "Tanggal panen tidak boleh sebelum tanggal tanam")
            }
            if (state.jumlah.isBlank()) put("jumlah_kg", "Jumlah panen wajib diisi")
            else if (jumlah == null) {
                put("jumlah_kg", "Isi angka tanpa titik ribuan, maksimal 2 angka di belakang koma")
            } else if (jumlah <= 0) put("jumlah_kg", "Jumlah panen harus lebih dari 0")
            else if (jumlah > 99_999_999.99) put("jumlah_kg", "Jumlah panen terlalu besar")
        }
        if (errors.isNotEmpty()) {
            state = state.copy(errors = errors)
            return
        }

        state = state.copy(menyimpan = true, pesan = null)
        viewModelScope.launch {
            val hasil = if (id == null) {
                repository.create(
                    PanenCreateRequest(
                        checkNotNull(tanaman).id, tanggal, checkNotNull(jumlah), catatan
                    )
                )
            } else {
                repository.update(id, PanenUpdateRequest(tanggal, checkNotNull(jumlah), catatan))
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