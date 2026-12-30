package com.example.frontend.util

/** Hasil pemanggilan API: berhasil atau gagal. */
sealed interface ApiResult<out T> {

    data class Success<T>(
        val data: T,
        val message: String
    ) : ApiResult<T>

    data class Error(
        val message: String,
        val httpCode: Int? = null,
        // Pesan validasi per kolom, contoh: "email" -> "Email sudah terdaftar"
        val fieldErrors: Map<String, String> = emptyMap()
    ) : ApiResult<Nothing>
}