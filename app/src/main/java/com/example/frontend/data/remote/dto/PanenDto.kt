package com.example.frontend.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PanenCreateRequest(
    @SerializedName("id_tanaman") val idTanaman: Int,
    @SerializedName("tanggal_panen") val tanggalPanen: String,
    @SerializedName("jumlah_kg") val jumlahKg: Double,
    @SerializedName("catatan") val catatan: String?
)

data class PanenUpdateRequest(
    @SerializedName("tanggal_panen") val tanggalPanen: String,
    @SerializedName("jumlah_kg") val jumlahKg: Double,
    @SerializedName("catatan") val catatan: String?
)

data class PanenDto(
    @SerializedName("id") val id: Int,
    @SerializedName("id_tanaman") val idTanaman: Int,
    @SerializedName("nama_tanaman") val namaTanaman: String,
    @SerializedName("tanggal_panen") val tanggalPanen: String,
    @SerializedName("jumlah_kg") val jumlahKg: Double,
    @SerializedName("sisa_kg") val sisaKg: Double,
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("created_at") val createdAt: String
)

