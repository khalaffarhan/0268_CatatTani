package com.example.frontend.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Untuk tambah dan ubah lahan. */
data class LahanRequest(
    @SerializedName("nama_lahan") val namaLahan: String,
    @SerializedName("luas_ha") val luasHa: Double,
    @SerializedName("lokasi") val lokasi: String
)

/** Kolom tanaman hanya terisi pada respons detail, tambah, dan ubah (REQ-17). */
data class LahanDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nama_lahan") val namaLahan: String,
    @SerializedName("luas_ha") val luasHa: Double,
    @SerializedName("lokasi") val lokasi: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("tanaman") val tanaman: List<TanamanRingkasDto>?
)

data class TanamanRingkasDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nama_tanaman") val namaTanaman: String,
    @SerializedName("tanggal_tanam") val tanggalTanam: String,
    @SerializedName("estimasi_panen") val estimasiPanen: String
)