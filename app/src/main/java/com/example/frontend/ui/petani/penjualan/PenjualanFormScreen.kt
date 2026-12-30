package com.example.frontend.ui.petani.penjualan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppButton
import com.example.frontend.ui.components.AppTextField
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.components.DateField
import com.example.frontend.ui.components.DropdownField
import com.example.frontend.ui.components.ErrorView
import com.example.frontend.ui.components.LoadingView
import com.example.frontend.util.DateUtils
import com.example.frontend.util.FormatUtils

@Composable
fun PenjualanFormScreen(
    viewModel: PenjualanFormViewModel,
    onTersimpan: (String) -> Unit,
    onKembali: () -> Unit
) {
    val state = viewModel.state
    val judul = if (viewModel.isUbah) "Ubah Penjualan" else "Tambah Penjualan"

    LaunchedEffect(state.pesanBerhasil) { state.pesanBerhasil?.let(onTersimpan) }

    Scaffold(topBar = { AppTopBar(judul, onBack = onKembali) }) { padding ->
        when {
            state.errorMuat != null ->
                ErrorView(state.errorMuat, viewModel::muat, Modifier.padding(padding))
            state.memuat -> LoadingView(Modifier.padding(padding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hasil panen tidak bisa diganti saat mengubah penjualan
                if (!viewModel.isUbah) {
                    DropdownField(
                        label = "Hasil panen yang dijual",
                        options = state.pilihanPanen,
                        selected = state.panen,
                        optionLabel = {
                            "${it.namaTanaman}, ${DateUtils.toDisplay(it.tanggalPanen)} (sisa ${FormatUtils.kg(it.sisaKg)})"
                        },
                        onSelected = viewModel::pilihPanen,
                        error = state.errors["id_panen"]
                    )
                }
                DateField(
                    label = "Tanggal jual",
                    value = state.tanggalJual,
                    onDateSelected = viewModel::ubahTanggal,
                    error = state.errors["tanggal_jual"]
                )
                AppTextField(
                    value = state.jumlah,
                    onValueChange = viewModel::ubahJumlah,
                    label = "Jumlah terjual (kg)",
                    error = state.errors["jumlah_kg"],
                    hint = "Contoh: 100 atau 100,5",
                    keyboardType = KeyboardType.Decimal
                )
                AppTextField(
                    value = state.harga,
                    onValueChange = viewModel::ubahHarga,
                    label = "Harga per kg (Rp)",
                    error = state.errors["harga_per_kg"],
                    hint = "Tulis tanpa titik, contoh: 5000",
                    keyboardType = KeyboardType.Decimal
                )
                AppTextField(
                    value = state.pembeli,
                    onValueChange = viewModel::ubahPembeli,
                    label = "Nama pembeli",
                    error = state.errors["pembeli"]
                )
                state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AppButton("Simpan", onClick = viewModel::simpan, isLoading = state.menyimpan)
            }
        }
    }
}