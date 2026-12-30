package com.example.frontend.data.remote.dto

import com.google.gson.annotations.SerializedName

/** dipilih = Penyuluh pendamping saat ini. */
data class PenyuluhDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("email") val email: String,
    @SerializedName("dipilih") val dipilih: Boolean
)

data class PilihPenyuluhRequest(
    @SerializedName("id_penyuluh") val idPenyuluh: Int
)

data class PetaniBinaanDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("email") val email: String
)

