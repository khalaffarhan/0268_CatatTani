package com.example.frontend.Lahan

import java.math.BigDecimal
import java.time.LocalDateTime

/** Model sesuai tabel `lahan` pada ERD. */
data class Lahan(
    val id: Int,
    val idUser: Int,
    val namaLahan: String,
    val luasHa: BigDecimal,
    val lokasi: String,
    val createdAt: String
)

/**
 * Penyimpanan sementara di memori (data hilang saat aplikasi ditutup).
 * Nanti diganti dengan pemanggilan API backend.
 */
class LahanRepository {
    private val data = mutableListOf<Lahan>()
    private var idBerikutnya = 1

    // REQ-16: daftar milik petani + pencarian berdasarkan nama
    fun cari(idUser: Int, kataKunci: String): List<Lahan> =
        data.filter {
            it.idUser == idUser && it.namaLahan.contains(kataKunci.trim(), ignoreCase = true)
        }

    // REQ-14: tambah lahan
    fun tambah(idUser: Int, nama: String, luas: BigDecimal, lokasi: String) {
        // LocalDateTime butuh minSdk 26
        data.add(Lahan(idBerikutnya++, idUser, nama, luas, lokasi, LocalDateTime.now().toString()))
    }

    // REQ-18: ubah, hanya untuk pemilik lahan
    fun ubah(idUser: Int, id: Int, nama: String, luas: BigDecimal, lokasi: String): Boolean {
        val index = data.indexOfFirst { it.id == id && it.idUser == idUser }
        if (index == -1) return false
        data[index] = data[index].copy(namaLahan = nama, luasHa = luas, lokasi = lokasi)
        return true
    }

    // REQ-19: hapus, hanya untuk pemilik lahan
    fun hapus(idUser: Int, id: Int): Boolean =
        data.removeAll { it.id == id && it.idUser == idUser }
}