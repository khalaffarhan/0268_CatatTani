package com.example.frontend.data.repository

import com.example.frontend.data.remote.api.PenjualanApi
import com.example.frontend.data.remote.dto.PenjualanCreateRequest
import com.example.frontend.data.remote.dto.PenjualanUpdateRequest

/** Penjualan: REQ-32 s/d REQ-37. */
class PenjualanRepository(private val api: PenjualanApi) {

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

    suspend fun create(request: PenjualanCreateRequest) = safeApiCall { api.create(request) }

    suspend fun update(id: Int, request: PenjualanUpdateRequest) =
        safeApiCall { api.update(id, request) }

    suspend fun delete(id: Int) = safeApiAction { api.delete(id) }
}