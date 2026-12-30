package com.example.frontend.ui.petani.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.frontend.ui.components.AppButton
import com.example.frontend.ui.components.AppTopBar
import com.example.frontend.ui.navigation.Routes

@Composable
fun BerandaPetaniScreen(onMenu: (String) -> Unit) {
    val menu = listOf(
        "Lahan" to Routes.LAHAN,
        "Tanaman" to Routes.TANAMAN,
        "Panen" to Routes.PANEN,
        "Penjualan" to Routes.PENJUALAN,
        "Jurnal Harian" to Routes.JURNAL,
        "Profil" to Routes.profil("petani")
    )

    Scaffold(topBar = { AppTopBar("Beranda Petani") }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            menu.forEach { (label, tujuan) ->
                AppButton(label, onClick = { onMenu(tujuan) })
            }
        }
    }
}