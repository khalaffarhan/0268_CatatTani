package com.example.frontend.data.remote.api

import com.example.frontend.data.remote.dto.ApiResponse
import com.example.frontend.data.remote.dto.TanamanCreateRequest
import com.example.frontend.data.remote.dto.TanamanDto
import com.example.frontend.data.remote.dto.TanamanUpdateRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint tanaman (REQ-20 s/d REQ-25). */
interface TanamanApi {
    @GET("api/tanaman")
    suspend fun getList(
        @Query("search") search: String? = null,
        @Query("id_lahan") idLahan: Int? = null
    ): Response<ApiResponse<List<TanamanDto>>>

    @GET("api/tanaman/{id}")
    suspend fun getDetail(@Path("id") id: Int): Response<ApiResponse<TanamanDto>>

    @POST("api/tanaman")
    suspend fun create(@Body body: TanamanCreateRequest): Response<ApiResponse<TanamanDto>>

    @PUT("api/tanaman/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: TanamanUpdateRequest): Response<ApiResponse<TanamanDto>>

    @DELETE("api/tanaman/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<Unit>>
}

