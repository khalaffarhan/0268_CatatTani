package com.example.frontend.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.tokenStore: DataStore<Preferences> by preferencesDataStore(name = "token_store")

/** Menyimpan access token dan refresh token (REQ-6, REQ-11, REQ-12). */
class TokenDataStore(context: Context) {

    private val store = context.applicationContext.tokenStore

    private val preferences: Flow<Preferences> = store.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    /** Bernilai false setelah token dihapus, dipakai untuk kembali ke Login. */
    val isLoggedIn: Flow<Boolean> = preferences
        .map { it[REFRESH_TOKEN] != null }
        .distinctUntilChanged()

    suspend fun getAccessToken(): String? = preferences.first()[ACCESS_TOKEN]

    suspend fun getRefreshToken(): String? = preferences.first()[REFRESH_TOKEN]

    /** Dipanggil setelah login berhasil. */
    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        store.edit {
            it[ACCESS_TOKEN] = accessToken
            it[REFRESH_TOKEN] = refreshToken
        }
    }

    /** Dipanggil setelah access token diperbarui. */
    suspend fun saveAccessToken(accessToken: String) {
        store.edit { it[ACCESS_TOKEN] = accessToken }
    }

    /** Dipanggil saat logout atau refresh token tidak valid. */
    suspend fun clear() {
        store.edit { it.clear() }
    }

    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }
}