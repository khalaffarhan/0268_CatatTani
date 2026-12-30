package com.example.frontend.data.remote.api

import com.example.frontend.data.remote.dto.ApiResponse
import com.example.frontend.data.remote.dto.JurnalDto
import com.example.frontend.data.remote.dto.JurnalRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint jurnal harian (REQ-38 s/d REQ-43). */
interface JurnalApi {
    @GET("api/jurnal-harian")
    suspend fun getList(
        @Query("search") search: String? = null,
        @Query("tanggal") tanggal: String? = null
    ): Response<ApiResponse<List<JurnalDto>>>

    @GET("api/jurnal-harian/{id}")
    suspend fun getDetail(@Path("id") id: Int): Response<ApiResponse<JurnalDto>>

    @POST("api/jurnal-harian")
    suspend fun create(@Body body: JurnalRequest): Response<ApiResponse<JurnalDto>>

    @PUT("api/jurnal-harian/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: JurnalRequest): Response<ApiResponse<JurnalDto>>

    @DELETE("api/jurnal-harian/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<Unit>>
}