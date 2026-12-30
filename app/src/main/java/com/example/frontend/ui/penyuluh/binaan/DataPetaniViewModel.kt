package com.example.frontend.ui.penyuluh.binaan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.data.repository.PenyuluhRepository
import com.example.frontend.util.ApiResult
import com.example.frontend.util.DateUtils
import com.example.frontend.util.FormatUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Jenis data yang bisa dilihat Penyuluh (REQ-50). */
enum class JenisData(val label: String) {
    LAHAN("Lahan"),
    TANAMAN("Tanaman"),
    PANEN("Panen"),
    PENJUALAN("Penjualan"),
    JURNAL("Jurnal Harian")
}

/** Satu baris data yang ditampilkan, hanya baca. */
data class ItemData(
    val id: Int,
    val judul: String,
    val rincian: List<String>
)

data class DataPetaniState(
    val jenis: JenisData? = null,
    val loading: Boolean = false,
    val daftar: List<ItemData> = emptyList(),
    val error: String? = null
)

/** Tidak ada fungsi tambah, ubah, maupun hapus (REQ-53). */
class DataPetaniViewModel(
    private val repository: PenyuluhRepository,
    private val idPetani: Int
) : ViewModel() {

    var state by mutableStateOf(DataPetaniState())
        private set

    private var job: Job? = null

    fun pilihJenis(jenis: JenisData?) {
        if (jenis == null) return
        state = state.copy(jenis = jenis)
        muat()
    }

    /** REQ-51 dan REQ-52: server memeriksa apakah Petani ini binaan Penyuluh. */
    fun muat() {
        val jenis = state.jenis ?: return
        job?.cancel()
        job = viewModelScope.launch {
            state = state.copy(loading = true, daftar = emptyList(), error = null)
            state = when (val hasil = ambil(jenis)) {
                is ApiResult.Success -> state.copy(loading = false, daftar = hasil.data)
                is ApiResult.Error -> state.copy(loading = false, error = hasil.message)
            }
        }
    }

    private suspend fun ambil(jenis: JenisData): ApiResult<List<ItemData>> = when (jenis) {
        JenisData.LAHAN -> repository.getLahanBinaan(idPetani).keItem {
            ItemData(
                it.id, it.namaLahan,
                listOf("Luas: ${FormatUtils.hektar(it.luasHa)}", "Lokasi: ${it.lokasi}")
            )
        }
        JenisData.TANAMAN -> repository.getTanamanBinaan(idPetani).keItem {
            ItemData(
                it.id, it.namaTanaman,
                listOf(
                    "Lahan: ${it.namaLahan}",
                    "Tanggal tanam: ${DateUtils.toDisplay(it.tanggalTanam)}",
                    "Estimasi panen: ${DateUtils.toDisplay(it.estimasiPanen)}",
                    "Status: ${it.status}"
                )
            )
        }
        JenisData.PANEN -> repository.getPanenBinaan(idPetani).keItem {
            ItemData(
                it.id, it.namaTanaman,
                listOf(
                    "Tanggal panen: ${DateUtils.toDisplay(it.tanggalPanen)}",
                    "Jumlah: ${FormatUtils.kg(it.jumlahKg)}",
                    "Sisa belum terjual: ${FormatUtils.kg(it.sisaKg)}",
                    "Catatan: ${it.catatan?.ifBlank { null } ?: "-"}"
                )
            )
        }
        JenisData.PENJUALAN -> repository.getPenjualanBinaan(idPetani).keItem {
            ItemData(
                it.id, it.pembeli,
                listOf(
                    "Tanggal jual: ${DateUtils.toDisplay(it.tanggalJual)}",
                    "Jumlah: ${FormatUtils.kg(it.jumlahKg)}",
                    "Harga per kg: ${FormatUtils.rupiah(it.hargaPerKg)}",
                    "Total: ${FormatUtils.rupiah(it.total)}"
                )
            )
        }
        JenisData.JURNAL -> repository.getJurnalBinaan(idPetani).keItem {
            ItemData(
                it.id, it.judul,
                listOf(
                    "Tanggal: ${DateUtils.toDisplay(it.tanggal)}",
                    "Lahan: ${it.namaLahan ?: "-"}",
                    "Catatan: ${it.catatan?.ifBlank { null } ?: "-"}"
                )
            )
        }
    }

    private fun <T> ApiResult<List<T>>.keItem(ubah: (T) -> ItemData): ApiResult<List<ItemData>> =
        when (this) {
            is ApiResult.Success -> ApiResult.Success(data.map(ubah), message)
            is ApiResult.Error -> this
        }
}