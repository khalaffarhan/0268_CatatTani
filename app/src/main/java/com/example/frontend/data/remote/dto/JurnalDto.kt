package com.example.frontend.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Untuk tambah dan ubah. Lahan dan catatan opsional. */
data class JurnalRequest(
    @SerializedName("id_lahan") val idLahan: Int?,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("judul") val judul: String,
    @SerializedName("catatan") val catatan: String?
)

data class JurnalDto(
    @SerializedName("id") val id: Int,
    @SerializedName("id_lahan") val idLahan: Int?,
    @SerializedName("nama_lahan") val namaLahan: String?,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("judul") val judul: String,
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("created_at") val createdAt: String
)

