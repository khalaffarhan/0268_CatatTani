package com.example.frontend.data.remote.api

import com.example.frontend.data.remote.dto.ApiResponse
import com.example.frontend.data.remote.dto.PanenCreateRequest
import com.example.frontend.data.remote.dto.PanenDto
import com.example.frontend.data.remote.dto.PanenUpdateRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint panen (REQ-26 s/d REQ-31). */
interface PanenApi {
    @GET("api/panen")
    suspend fun getList(
        @Query("search") search: String? = null,
        @Query("tanggal_dari") tanggalDari: String? = null,
        @Query("tanggal_sampai") tanggalSampai: String? = null
    ): Response<ApiResponse<List<PanenDto>>>

    @GET("api/panen/{id}")
    suspend fun getDetail(@Path("id") id: Int): Response<ApiResponse<PanenDto>>

    @POST("api/panen")
    suspend fun create(@Body body: PanenCreateRequest): Response<ApiResponse<PanenDto>>

    @PUT("api/panen/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: PanenUpdateRequest): Response<ApiResponse<PanenDto>>

    @DELETE("api/panen/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<Unit>>
}