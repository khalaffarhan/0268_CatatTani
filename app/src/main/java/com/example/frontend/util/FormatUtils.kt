package com.example.frontend.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/** Format angka, uang, dan satuan (hektar dan kilogram). */
object FormatUtils {

    private val localeId = Locale.forLanguageTag("id-ID")

    // Angka tanpa pemisah ribuan, maksimal 2 angka di belakang koma
    private val polaAngka = Regex("""^\d+([.,]\d{1,2})?$""")

    fun angka(nilai: Double): String =
        NumberFormat.getNumberInstance(localeId).apply {
            maximumFractionDigits = 2
        }.format(nilai)

    fun rupiah(nilai: Double): String = "Rp ${angka(nilai)}"

    fun kg(nilai: Double): String = "${angka(nilai)} kg"

    fun hektar(nilai: Double): String = "${angka(nilai)} ha"

    /**
     * Mengubah isian pengguna menjadi angka. Koma dan titik dianggap desimal.
     * "1.000" ditolak (null) agar tidak terbaca sebagai 1.
     */
    fun parseAngka(teks: String): Double? {
        val bersih = teks.trim()
        if (!polaAngka.matches(bersih)) return null
        return bersih.replace(',', '.').toDouble()
    }

    /** Untuk mengisi kolom pada form ubah, contoh: 1500.0 -> "1500". */
    fun angkaUntukInput(nilai: Double): String =
        BigDecimal.valueOf(nilai)
            .stripTrailingZeros()
            .toPlainString()
            .replace('.', ',')
}