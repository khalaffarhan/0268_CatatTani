package com.example.frontend.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TanamanCreateRequest(
    @SerializedName("id_lahan") val idLahan: Int,
    @SerializedName("nama_tanaman") val namaTanaman: String,
    @SerializedName("tanggal_tanam") val tanggalTanam: String,
    @SerializedName("estimasi_panen") val estimasiPanen: String
)

/** Lahan tidak bisa diganti saat mengubah tanaman. */
data class TanamanUpdateRequest(
    @SerializedName("nama_tanaman") val namaTanaman: String,
    @SerializedName("tanggal_tanam") val tanggalTanam: String,
    @SerializedName("estimasi_panen") val estimasiPanen: String
)

data class TanamanDto(
    @SerializedName("id") val id: Int,
    @SerializedName("id_lahan") val idLahan: Int,
    @SerializedName("nama_lahan") val namaLahan: String,
    @SerializedName("nama_tanaman") val namaTanaman: String,
    @SerializedName("tanggal_tanam") val tanggalTanam: String,
    @SerializedName("estimasi_panen") val estimasiPanen: String,
    @SerializedName("status") val status: String,
    @SerializedName("created_at") val createdAt: String
)

