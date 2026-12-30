package com.example.frontend.data.repository

import com.example.frontend.data.remote.api.PanenApi
import com.example.frontend.data.remote.dto.PanenCreateRequest
import com.example.frontend.data.remote.dto.PanenUpdateRequest

/** Panen: REQ-26 s/d REQ-31. */
class PanenRepository(private val api: PanenApi) {

    suspend fun getList(
        search: String? = null,
        tanggalDari: String? = null,
        tanggalSampai: String? = null
    ) = safeApiCall {
        api.getList(
            search = search?.trim()?.ifBlank { null },
            tanggalDari = tanggalDari,
            tanggalSampai = tanggalSampai
        )
    }

    suspend fun getDetail(id: Int) = safeApiCall { api.getDetail(id) }

    suspend fun create(request: PanenCreateRequest) = safeApiCall { api.create(request) }

    suspend fun update(id: Int, request: PanenUpdateRequest) =
        safeApiCall { api.update(id, request) }

    suspend fun delete(id: Int) = safeApiAction { api.delete(id) }
}