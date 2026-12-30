package com.example.frontend.data.repository

import com.example.frontend.data.local.TokenDataStore
import com.example.frontend.data.remote.api.AuthApi
import com.example.frontend.data.remote.dto.LoginRequest
import com.example.frontend.data.remote.dto.RefreshTokenRequest
import com.example.frontend.data.remote.dto.RegisterRequest
import com.example.frontend.data.remote.dto.UserDto
import com.example.frontend.util.ApiResult
import com.example.frontend.util.JwtUtils

/** Autentikasi: REQ-1 s/d REQ-12. */
class AuthRepository(
    private val api: AuthApi,
    private val tokenStore: TokenDataStore
) {
    val isLoggedIn = tokenStore.isLoggedIn

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        role: String
    ): ApiResult<UserDto> = safeApiCall {
        api.register(RegisterRequest(nama.trim(), email.trim(), password, role))
    }

    /** Menyimpan token lalu mengembalikan role untuk membuka beranda (REQ-6). */
    suspend fun login(email: String, password: String): ApiResult<String> {
        val hasil = safeApiCall { api.login(LoginRequest(email.trim(), password)) }
        return when (hasil) {
            is ApiResult.Success -> {
                tokenStore.saveTokens(hasil.data.accessToken, hasil.data.refreshToken)
                ApiResult.Success(hasil.data.user.role, hasil.message)
            }
            is ApiResult.Error -> hasil
        }
    }

    /** Dipanggil saat aplikasi dibuka (REQ-8). Null berarti tampilkan Login. */
    suspend fun checkSession(): String? {
        val accessToken = tokenStore.getAccessToken()
        if (accessToken != null && !JwtUtils.isExpired(accessToken)) {
            return JwtUtils.getRole(accessToken)
        }

        val refreshToken = tokenStore.getRefreshToken() ?: return null
        val hasil = safeApiCall { api.refresh(RefreshTokenRequest(refreshToken)) }
        return when (hasil) {
            is ApiResult.Success -> {
                tokenStore.saveAccessToken(hasil.data.accessToken)
                JwtUtils.getRole(hasil.data.accessToken)
            }
            is ApiResult.Error -> {
                if (hasil.httpCode == 401) tokenStore.clear()
                null
            }
        }
    }

    /** Token di HP dihapus setelah server berhasil mencabutnya (REQ-12). */
    suspend fun logout(): ApiResult<Unit> {
        val refreshToken = tokenStore.getRefreshToken()
        if (refreshToken == null) {
            tokenStore.clear()
            return ApiResult.Success(Unit, "Logout berhasil")
        }

        val hasil = safeApiAction { api.logout(RefreshTokenRequest(refreshToken)) }
        if (hasil is ApiResult.Success) tokenStore.clear()
        return hasil
    }
}