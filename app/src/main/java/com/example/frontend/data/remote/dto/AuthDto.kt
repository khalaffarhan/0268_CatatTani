package com.example.frontend.data.remote.dto

import com.google.gson.annotations.SerializedName

/** REQ-1. Role: "petani" atau "penyuluh". */
data class RegisterRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String
)

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/** Dipakai untuk refresh dan logout. */
data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String,
    @SerializedName("id_penyuluh") val idPenyuluh: Int?
)

data class LoginData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("user") val user: UserDto
)

data class AccessTokenData(
    @SerializedName("access_token") val accessToken: String
)

