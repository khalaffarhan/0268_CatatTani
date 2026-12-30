package com.example.frontend.data.repository

import com.example.frontend.data.remote.api.PenyuluhApi
import com.example.frontend.data.remote.dto.PilihPenyuluhRequest

/** Pilih Penyuluh dan pemantauan Petani binaan. */
class PenyuluhRepository(private val api: PenyuluhApi) {

    // Sisi Petani (REQ-44 s/d REQ-47)
    suspend fun getPenyuluh() = safeApiCall { api.getPenyuluh() }

    suspend fun pilihPenyuluh(idPenyuluh: Int) =
        safeApiCall { api.pilihPenyuluh(PilihPenyuluhRequest(idPenyuluh)) }

    // Sisi Penyuluh, hanya baca (REQ-48 s/d REQ-53)
    suspend fun getPetaniBinaan(search: String? = null) =
        safeApiCall { api.getPetaniBinaan(search?.trim()?.ifBlank { null }) }

    suspend fun getLahanBinaan(idPetani: Int) =
        safeApiCall { api.getLahanBinaan(idPetani) }

    suspend fun getTanamanBinaan(idPetani: Int) =
        safeApiCall { api.getTanamanBinaan(idPetani) }

    suspend fun getPanenBinaan(idPetani: Int) =
        safeApiCall { api.getPanenBinaan(idPetani) }

    suspend fun getPenjualanBinaan(idPetani: Int) =
        safeApiCall { api.getPenjualanBinaan(idPetani) }

    suspend fun getJurnalBinaan(idPetani: Int) =
        safeApiCall { api.getJurnalBinaan(idPetani) }
}