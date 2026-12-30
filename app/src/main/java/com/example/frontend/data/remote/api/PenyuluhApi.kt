package com.example.frontend.data.remote.api

import com.example.frontend.data.remote.dto.ApiResponse
import com.example.frontend.data.remote.dto.JurnalDto
import com.example.frontend.data.remote.dto.LahanDto
import com.example.frontend.data.remote.dto.PanenDto
import com.example.frontend.data.remote.dto.PenjualanDto
import com.example.frontend.data.remote.dto.PenyuluhDto
import com.example.frontend.data.remote.dto.PetaniBinaanDto
import com.example.frontend.data.remote.dto.PilihPenyuluhRequest
import com.example.frontend.data.remote.dto.TanamanDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Pilih Penyuluh (REQ-44 s/d REQ-47) dan data binaan, hanya baca (REQ-48 s/d REQ-53). */
interface PenyuluhApi {
    @GET("api/penyuluh")
    suspend fun getPenyuluh(): Response<ApiResponse<List<PenyuluhDto>>>

    @PUT("api/petani/penyuluh")
    suspend fun pilihPenyuluh(@Body body: PilihPenyuluhRequest): Response<ApiResponse<PenyuluhDto>>

    @GET("api/penyuluh/petani-binaan")
    suspend fun getPetaniBinaan(@Query("search") search: String? = null): Response<ApiResponse<List<PetaniBinaanDto>>>

    @GET("api/penyuluh/petani-binaan/{id}/lahan")
    suspend fun getLahanBinaan(@Path("id") idPetani: Int): Response<ApiResponse<List<LahanDto>>>

    @GET("api/penyuluh/petani-binaan/{id}/tanaman")
    suspend fun getTanamanBinaan(@Path("id") idPetani: Int): Response<ApiResponse<List<TanamanDto>>>

    @GET("api/penyuluh/petani-binaan/{id}/panen")
    suspend fun getPanenBinaan(@Path("id") idPetani: Int): Response<ApiResponse<List<PanenDto>>>

    @GET("api/penyuluh/petani-binaan/{id}/penjualan")
    suspend fun getPenjualanBinaan(@Path("id") idPetani: Int): Response<ApiResponse<List<PenjualanDto>>>

    @GET("api/penyuluh/petani-binaan/{id}/jurnal-harian")
    suspend fun getJurnalBinaan(@Path("id") idPetani: Int): Response<ApiResponse<List<JurnalDto>>>
}