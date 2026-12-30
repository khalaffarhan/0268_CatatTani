package com.example.frontend.data.remote.api

import com.example.frontend.data.remote.dto.AccessTokenData
import com.example.frontend.data.remote.dto.ApiResponse
import com.example.frontend.data.remote.dto.LoginData
import com.example.frontend.data.remote.dto.LoginRequest
import com.example.frontend.data.remote.dto.RefreshTokenRequest
import com.example.frontend.data.remote.dto.RegisterRequest
import com.example.frontend.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** Endpoint autentikasi (REQ-1 s/d REQ-12). */
interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshTokenRequest): Response<ApiResponse<AccessTokenData>>

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshTokenRequest): Response<ApiResponse<Unit>>
}

