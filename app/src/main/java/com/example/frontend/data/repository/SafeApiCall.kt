package com.example.frontend.data.repository

import com.example.frontend.data.remote.dto.ApiResponse
import com.example.frontend.util.ApiResult
import com.google.gson.Gson
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.Response

/** Untuk permintaan yang mengembalikan data. */
internal suspend fun <T> safeApiCall(
    call: suspend () -> Response<ApiResponse<T>>
): ApiResult<T> = execute(call) { body ->
    val data = body.data
    if (data == null) ApiResult.Error("Data dari server kosong")
    else ApiResult.Success(data, body.message)
}

/** Untuk permintaan tanpa data, misalnya hapus dan logout. */
internal suspend fun safeApiAction(
    call: suspend () -> Response<ApiResponse<Unit>>
): ApiResult<Unit> = execute(call) { body ->
    ApiResult.Success(Unit, body.message)
}

private suspend fun <T, R> execute(
    call: suspend () -> Response<ApiResponse<T>>,
    onSuccess: (ApiResponse<T>) -> ApiResult<R>
): ApiResult<R> =
    try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) onSuccess(body)
        else parseError(response)
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internet.")
    } catch (e: Exception) {
        ApiResult.Error("Terjadi kesalahan. Silakan coba lagi.")
    }

/** Mengambil pesan dan kesalahan per kolom dari respons gagal. */
private fun parseError(response: Response<*>): ApiResult.Error {
    val body = try {
        Gson().fromJson(response.errorBody()?.string(), ApiResponse::class.java)
    } catch (e: Exception) {
        null
    }
    return ApiResult.Error(
        message = body?.message ?: "Terjadi kesalahan (${response.code()})",
        httpCode = response.code(),
        fieldErrors = body?.errors?.associate { it.field to it.message }.orEmpty()
    )
}