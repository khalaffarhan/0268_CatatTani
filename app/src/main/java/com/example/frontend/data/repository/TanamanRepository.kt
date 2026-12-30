package com.example.frontend.data.repository

import com.example.frontend.data.remote.api.TanamanApi
import com.example.frontend.data.remote.dto.TanamanCreateRequest
import com.example.frontend.data.remote.dto.TanamanUpdateRequest

/** Tanaman: REQ-20 s/d REQ-25. */
class TanamanRepository(private val api: TanamanApi) {

    suspend fun getList(
        search: String? = null,
        idLahan: Int? = null
    ) = safeApiCall {
        api.getList(
            search = search?.trim()?.ifBlank { null },
            idLahan = idLahan
        )
    }

    suspend fun getDetail(id: Int) = safeApiCall { api.getDetail(id) }

    suspend fun create(request: TanamanCreateRequest) = safeApiCall { api.create(request) }

    suspend fun update(id: Int, request: TanamanUpdateRequest) =
        safeApiCall { api.update(id, request) }

    suspend fun delete(id: Int) = safeApiAction { api.delete(id) }
}