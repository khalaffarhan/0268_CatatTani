package com.example.frontend.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Backend memakai format tanggal yyyy-MM-dd.
 * Zona UTC dipakai karena DatePicker Compose memberikan waktu dalam UTC.
 */
object DateUtils {

    private val localeId = Locale.forLanguageTag("id-ID")

    private fun formatter(pola: String, locale: Locale) =
        SimpleDateFormat(pola, locale).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }

    /** Dari DatePicker ke format backend. */
    fun millisToApiDate(millis: Long): String =
        formatter("yyyy-MM-dd", Locale.US).format(Date(millis))

    /** Dari format backend ke DatePicker (saat mengubah data). */
    fun apiDateToMillis(tanggal: String): Long? =
        try {
            formatter("yyyy-MM-dd", Locale.US).parse(tanggal)?.time
        } catch (e: Exception) {
            null
        }

    /** Untuk ditampilkan, contoh: 30 Desember 2026. */
    fun toDisplay(tanggal: String): String {
        val millis = apiDateToMillis(tanggal) ?: return tanggal
        return formatter("d MMMM yyyy", localeId).format(Date(millis))
    }
}