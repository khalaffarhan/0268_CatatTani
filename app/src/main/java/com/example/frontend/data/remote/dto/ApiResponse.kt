package com.example.frontend.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Bentuk semua respons backend. */
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T?,
    @SerializedName("errors") val errors: List<FieldError>?,
    @SerializedName("code") val code: String?
)

/** Pesan validasi pada satu kolom. */
data class FieldError(
    @SerializedName("field") val field: String,
    @SerializedName("message") val message: String
)