package com.example.frontend.data.repository

import com.example.frontend.data.remote.api.JurnalApi
import com.example.frontend.data.remote.dto.JurnalRequest

/** Jurnal harian: REQ-38 s/d REQ-43. */
class JurnalRepository(private val api: JurnalApi) {

    suspend fun getList(
        search: String? = null,
        tanggal: String? = null
    ) = safeApiCall {
        api.getList(
            search = search?.trim()?.ifBlank { null },
            tanggal = tanggal
        )
    }

    suspend fun getDetail(id: Int) = safeApiCall { api.getDetail(id) }

    suspend fun create(request: JurnalRequest) = safeApiCall { api.create(request) }

    suspend fun update(id: Int, request: JurnalRequest) =
        safeApiCall { api.update(id, request) }

    suspend fun delete(id: Int) = safeApiAction { api.delete(id) }
}