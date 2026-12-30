package com.example.frontend.util

/** Hasil pemanggilan API: berhasil atau gagal. */
sealed interface ApiResult<out T> {

    data class Success<T>(
        val data: T,
        val message: String
    ) : ApiResult<T>

    