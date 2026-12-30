package com.example.frontend.data.remote.api

import com.example.frontend.data.remote.dto.ApiResponse
import com.example.frontend.data.remote.dto.LahanDto
import com.example.frontend.data.remote.dto.LahanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint lahan (REQ-14 s/d REQ-19). */
interface LahanApi {
    @GET("api/lahan")
    suspend fun getList(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<LahanDto>>>

    @GET("api/lahan/{id}")
    suspend fun getDetail(@Path("id") id: Int): Response<ApiResponse<LahanDto>>

    @POST("api/lahan")
    suspend fun create(@Body body: LahanRequest): Response<ApiResponse<LahanDto>>

    @PUT("api/lahan/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: LahanRequest): Response<ApiResponse<LahanDto>>

    @DELETE("api/lahan/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ApiResponse<Unit>>
}

