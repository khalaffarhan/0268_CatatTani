package com.example.frontend.ui.petani.penjualan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.remote.dto.PanenDto
import com.example.frontend.data.remote.dto.PenjualanCreateRequest
import com.example.frontend.data.remote.dto.PenjualanUpdateRequest
import com.example.frontend.data.repository.PanenRepository
import com.example.frontend.data.repository.PenjualanRepository
import com.example.frontend.util.ApiResult
import com.example.frontend.util.FormatUtils
import kotlin.math.roundToLong
import kotlinx.coroutines.launch

data class PenjualanFormState(
    val pilihanPanen: List<PanenDto> = emptyList(),
    val panen: PanenDto? = null,
    val tanggalJual: String = "",
    val jumlah: String = "",
    val harga: String = "",
    val pembeli: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesan: String? = null,
    val memuat: Boolean = true,
    val errorMuat: String? = null,
    val menyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

/** id null untuk tambah. idPanenAwal berasal dari panen yang dipilih pada daftar. */
class PenjualanFormViewModel(
    private val repository: PenjualanRepository,
    private val panenRepository: PanenRepository,
    private val id: Int?,
    private val idPanenAwal: Int?
) : ViewModel() {

    var state by mutableStateOf(PenjualanFormState())
        private set

    val isUbah = id != null

    init {
        muat()
    }

    fun muat() {
        state = state.copy(memuat = true, errorMuat = null)
        viewModelScope.launch {
            state = if (id == null) muatPilihanPanen() else muatPenjualan(id)
        }
    }

    private suspend fun muatPilihanPanen(): PenjualanFormState =
        when (val hasil = panenRepository.getList()) {
            is ApiResult.Success -> state.copy(
                memuat = false,
                pilihanPanen = hasil.data,
                panen = hasil.data.find { it.id == idPanenAwal }
            )
            is ApiResult.Error -> state.copy(memuat = false, errorMuat = hasil.message)
        }

    private suspend fun muatPenjualan(idPenjualan: Int): PenjualanFormState =
        when (val hasil = repository.getDetail(idPenjualan)) {
            is ApiResult.Success -> state.copy(
                memuat = false,
                tanggalJual = hasil.data.tanggalJual,
                jumlah = FormatUtils.angkaUntukInput(hasil.data.jumlahKg),
                harga = FormatUtils.angkaUntukInput(hasil.data.hargaPerKg),
                pembeli = hasil.data.pembeli
            )
            is ApiResult.Error -> state.copy(memuat = false, errorMuat = hasil.message)
        }

    fun pilihPanen(v: PanenDto?) {
        state = state.copy(panen = v, errors = state.errors - "id_panen" - "jumlah_kg")
    }

    fun ubahTanggal(v: String) {
        state = state.copy(tanggalJual = v, errors = state.errors - "tanggal_jual")
    }

    fun ubahJumlah(v: String) {
        state = state.copy(jumlah = v, errors = state.errors - "jumlah_kg")
    }

    fun ubahHarga(v: String) {
        state = state.copy(harga = v, errors = state.errors - "harga_per_kg")
    }

    fun ubahPembeli(v: String) {
        state = state.copy(pembeli = v, errors = state.errors - "pembeli")
    }

    /**
     * REQ-33 dan REQ-36. Total dihitung server. Saat ubah, sisa hasil panen
     * diperiksa server, lalu pesannya tampil pada kolom jumlah.
     */
    fun simpan() {
        if (state.menyimpan) return

        val panen = state.panen
        val tanggal = state.tanggalJual
        val jumlah = FormatUtils.parseAngka(state.jumlah)
        val harga = FormatUtils.parseAngka(state.harga)
        val pembeli = state.pembeli.trim()

        val errors = buildMap {
            if (!isUbah && panen == null) put("id_panen", "Hasil panen wajib dipilih")
            if (tanggal.isEmpty()) put("tanggal_jual", "Tanggal jual wajib diisi")

            if (state.jumlah.isBlank()) put("jumlah_kg", "Jumlah terjual wajib diisi")
            else if (jumlah == null) {
                put("jumlah_kg", "Isi angka tanpa titik ribuan, maksimal 2 angka di belakang koma")
            } else if (jumlah <= 0) put("jumlah_kg", "Jumlah terjual harus lebih dari 0")
            else if (jumlah > 99_999_999.99) put("jumlah_kg", "Jumlah terjual terlalu besar")
            else if (!isUbah && panen != null &&
                (jumlah * 100).roundToLong() > (panen.sisaKg * 100).roundToLong()
            ) {
                put(
                    "jumlah_kg",
                    "Jumlah terjual melebihi sisa hasil panen (${FormatUtils.kg(panen.sisaKg)})"
                )
            }

            if (state.harga.isBlank()) put("harga_per_kg", "Harga per kg wajib diisi")
            else if (harga == null) {
                put("harga_per_kg", "Isi angka tanpa titik ribuan, maksimal 2 angka di belakang koma")
            } else if (harga <= 0) put("harga_per_kg", "Harga per kg harus lebih dari 0")
            else if (harga > 9_999_999_999.99) put("harga_per_kg", "Harga per kg terlalu besar")

            if (pembeli.isEmpty()) put("pembeli", "Nama pembeli wajib diisi")
            else if (pembeli.length > 100) put("pembeli", "Nama pembeli maksimal 100 karakter")
        }
        if (errors.isNotEmpty()) {
            state = state.copy(errors = errors)
            return
        }

        state = state.copy(menyimpan = true, pesan = null)
        viewModelScope.launch {
            val hasil = if (id == null) {
                repository.create(
                    PenjualanCreateRequest(
                        checkNotNull(panen).id, tanggal,
                        checkNotNull(jumlah), checkNotNull(harga), pembeli
                    )
                )
            } else {
                repository.update(
                    id,
                    PenjualanUpdateRequest(
                        tanggal, checkNotNull(jumlah), checkNotNull(harga), pembeli
                    )
                )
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