package com.example.frontend.data.repository

import com.example.frontend.data.remote.api.LahanApi
import com.example.frontend.data.remote.dto.LahanRequest

/** Lahan: REQ-14 s/d REQ-19. */
class LahanRepository(private val api: LahanApi) {

    suspend fun getList(
        search: String? = null
    ) = safeApiCall {
        api.getList(
            search = search?.trim()?.ifBlank { null }
        )
    }

    suspend fun getDetail(id: Int) = safeApiCall { api.getDetail(id) }

    suspend fun create(request: LahanRequest) = safeApiCall { api.create(request) }

    suspend fun update(id: Int, request: LahanRequest) =
        safeApiCall { api.update(id, request) }

    suspend fun delete(id: Int) = safeApiAction { api.delete(id) }
}