package com.example.frontend.data.remote.api

import com.example.frontend.data.remote.dto.ApiResponse
import com.example.frontend.data.remote.dto.PenjualanCreateRequest
import com.example.frontend.data.remote.dto.PenjualanDto
import com.example.frontend.data.remote.dto.PenjualanUpdateRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint penjualan (REQ-32 s/d REQ-37). */
interface PenjualanApi {
    @GET("api/penjualan")
    suspend fun getList(
        @Query("search") search: String? = null,
        @Query("tanggal_dari") tanggalDari: String? = null,
        @Query("tanggal_sampai") tanggalSampai: String? = null
    ): Response<ApiResponse<List<PenjualanDto>>>

    @GET("api/penjualan/{id}")
    suspend fun getDetail(@Path("id") id: Int): Response<ApiResponse<PenjualanDto>>

    @POST("api/penjualan")
    suspend fun create(@Body body: PenjualanCreateRequest): Response<ApiResponse<PenjualanDto>>

    @PUT("api/penjualan/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: PenjualanUpdateRequest): Response<ApiResponse<PenjualanDto>>

    @DELETE("api/penjualan/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<Unit>>
}