package com.example.frontend.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PenjualanCreateRequest(
    @SerializedName("id_panen") val idPanen: Int,
    @SerializedName("tanggal_jual") val tanggalJual: String,
    @SerializedName("jumlah_kg") val jumlahKg: Double,
    @SerializedName("harga_per_kg") val hargaPerKg: Double,
    @SerializedName("pembeli") val pembeli: String
)

data class PenjualanUpdateRequest(
    @SerializedName("tanggal_jual") val tanggalJual: String,
    @SerializedName("jumlah_kg") val jumlahKg: Double,
    @SerializedName("harga_per_kg") val hargaPerKg: Double,
    @SerializedName("pembeli") val pembeli: String
)

/** Total dihitung oleh backend. */
data class PenjualanDto(
    @SerializedName("id") val id: Int,
    @SerializedName("id_panen") val idPanen: Int,
    @SerializedName("nama_tanaman") val namaTanaman: String,
    @SerializedName("tanggal_jual") val tanggalJual: String,
    @SerializedName("jumlah_kg") val jumlahKg: Double,
    @SerializedName("harga_per_kg") val hargaPerKg: Double,
    @SerializedName("pembeli") val pembeli: String,
    @SerializedName("total") val total: Double,
    @SerializedName("created_at") val createdAt: String
)

