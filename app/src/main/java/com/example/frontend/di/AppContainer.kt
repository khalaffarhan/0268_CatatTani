package com.example.frontend.di

import android.content.Context
import com.example.frontend.data.local.TokenDataStore
import com.example.frontend.data.remote.ApiClient
import com.example.frontend.data.repository.AuthRepository
import com.example.frontend.data.repository.JurnalRepository
import com.example.frontend.data.repository.LahanRepository
import com.example.frontend.data.repository.PanenRepository
import com.example.frontend.data.repository.PenjualanRepository
import com.example.frontend.data.repository.PenyuluhRepository
import com.example.frontend.data.repository.TanamanRepository

/** Tempat membuat objek yang dipakai bersama oleh seluruh aplikasi. */
class AppContainer(context: Context) {

    private val tokenStore = TokenDataStore(context)
    private val apiClient = ApiClient(tokenStore)

    val authRepository = AuthRepository(apiClient.authApi, tokenStore)
    val lahanRepository = LahanRepository(apiClient.lahanApi)
    val tanamanRepository = TanamanRepository(apiClient.tanamanApi)
    val panenRepository = PanenRepository(apiClient.panenApi)
    val penjualanRepository = PenjualanRepository(apiClient.penjualanApi)
    val jurnalRepository = JurnalRepository(apiClient.jurnalApi)
    val penyuluhRepository = PenyuluhRepository(apiClient.penyuluhApi)
}