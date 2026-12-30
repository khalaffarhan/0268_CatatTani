package com.example.frontend.ui.navigation

/** Nama tujuan navigasi. */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val BERANDA_PETANI = "beranda_petani"
    const val BERANDA_PENYULUH = "beranda_penyuluh"
    const val PROFIL = "profil/{role}"
    const val LAHAN = "lahan"
    const val TANAMAN = "tanaman"
    const val PANEN = "panen"
    const val PENJUALAN = "penjualan"
    const val JURNAL = "jurnal"
    const val PILIH_PENYULUH = "pilih_penyuluh"
    const val PETANI_BINAAN = "petani_binaan"

    fun profil(role: String) = "profil/$role"

    /** Tujuan setelah autentikasi, sesuai role (REQ-6). */
    fun beranda(role: String?) = when (role) {
        "petani" -> BERANDA_PETANI
        "penyuluh" -> BERANDA_PENYULUH
        else -> LOGIN
    }
}