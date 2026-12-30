package com.example.frontend.data.remote

import com.example.frontend.BuildConfig
import com.example.frontend.data.local.TokenDataStore
import com.example.frontend.data.remote.api.AuthApi
import com.example.frontend.data.remote.api.JurnalApi
import com.example.frontend.data.remote.api.LahanApi
import com.example.frontend.data.remote.api.PanenApi
import com.example.frontend.data.remote.api.PenjualanApi
import com.example.frontend.data.remote.api.PenyuluhApi
import com.example.frontend.data.remote.api.TanamanApi
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Membuat koneksi Retrofit ke backend. */
class ApiClient(tokenStore: TokenDataStore) {

    private fun clientBuilder() = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)

    private fun retrofit(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Tanpa token: register, login, refresh, logout
    val authApi: AuthApi = retrofit(clientBuilder().build())
        .create(AuthApi::class.java)

    // Dengan token dan pembaruan token otomatis
    private val protectedRetrofit = retrofit(
        clientBuilder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore, authApi))
            .build()
    )

    val lahanApi: LahanApi = protectedRetrofit.create(LahanApi::class.java)
    val tanamanApi: TanamanApi = protectedRetrofit.create(TanamanApi::class.java)
    val panenApi: PanenApi = protectedRetrofit.create(PanenApi::class.java)
    val penjualanApi: PenjualanApi = protectedRetrofit.create(PenjualanApi::class.java)
    val jurnalApi: JurnalApi = protectedRetrofit.create(JurnalApi::class.java)
    val penyuluhApi: PenyuluhApi = protectedRetrofit.create(PenyuluhApi::class.java)
}