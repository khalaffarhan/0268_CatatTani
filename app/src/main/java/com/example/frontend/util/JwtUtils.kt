package com.example.frontend.util

import android.util.Base64
import org.json.JSONObject

/** Membaca isi access token (REQ-8). Keaslian token tetap diperiksa server. */
object JwtUtils {

    /** Role pengguna: "petani" atau "penyuluh". Null jika token rusak. */
    fun getRole(token: String): String? =
        decodePayload(token)?.optString("role")?.takeIf { it.isNotBlank() }

    /** True jika token sudah kedaluwarsa atau tidak bisa dibaca. */
    fun isExpired(token: String): Boolean {
        val exp = decodePayload(token)?.optLong("exp", 0L) ?: return true
        val sekarang = System.currentTimeMillis() / 1000
        return exp <= sekarang
    }

    private fun decodePayload(token: String): JSONObject? {
        val bagian = token.split(".")
        if (bagian.size != 3) return null

        return try {
            val bytes = Base64.decode(
                bagian[1],
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            JSONObject(String(bytes, Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
    }
}