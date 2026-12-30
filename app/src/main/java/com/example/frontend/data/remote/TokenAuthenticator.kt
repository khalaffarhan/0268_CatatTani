package com.example.frontend.data.remote

import com.example.frontend.data.local.TokenDataStore
import com.example.frontend.data.remote.api.AuthApi
import com.example.frontend.data.remote.dto.RefreshTokenRequest
import java.io.IOException
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Dipanggil OkHttp saat server membalas 401.
 * Memperbarui access token lalu mengulangi permintaan semula (REQ-10).
 */
class TokenAuthenticator(
    private val tokenStore: TokenDataStore,
    private val authApi: AuthApi
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Sudah pernah diulang: berhenti agar tidak berputar terus
        if (response.priorResponse != null) return null

        // Hanya satu pembaruan token dalam satu waktu
        synchronized(this) {
            val headerLama = response.request.header("Authorization")
            val tokenSekarang = runBlocking { tokenStore.getAccessToken() }

            // Token sudah diperbarui oleh permintaan lain
            if (tokenSekarang != null && headerLama != "Bearer $tokenSekarang") {
                return ulangi(response.request, tokenSekarang)
            }

            val tokenBaru = perbaruiToken() ?: return null
            return ulangi(response.request, tokenBaru)
        }
    }

    private fun perbaruiToken(): String? = runBlocking {
        val refreshToken = tokenStore.getRefreshToken() ?: return@runBlocking null

        val hasil = try {
            authApi.refresh(RefreshTokenRequest(refreshToken))
        } catch (e: Exception) {
            // Gangguan jaringan: token jangan dihapus
            throw IOException("Gagal memperbarui token", e)
        }

        val accessToken = hasil.body()?.data?.accessToken
        when {
            hasil.isSuccessful && accessToken != null -> {
                tokenStore.saveAccessToken(accessToken)
                accessToken
            }
            // Refresh token tidak valid, dicabut, atau kedaluwarsa (REQ-11)
            hasil.code() == 401 -> {
                tokenStore.clear()
                null
            }
            else -> throw IOException("Server bermasalah (${hasil.code()})")
        }
    }

    private fun ulangi(request: Request, token: String): Request =
        request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
}