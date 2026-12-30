package com.example.frontend.ui.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.frontend.di.AppContainer
import com.example.frontend.ui.petani.penjualan.PenjualanDetailScreen
import com.example.frontend.ui.petani.penjualan.PenjualanDetailViewModel
import com.example.frontend.ui.petani.penjualan.PenjualanFormScreen
import com.example.frontend.ui.petani.penjualan.PenjualanFormViewModel
import com.example.frontend.ui.petani.penjualan.PenjualanListScreen
import com.example.frontend.ui.petani.penjualan.PenjualanListViewModel

private const val PESAN = "pesan"

fun NavGraphBuilder.penjualanGraph(nav: NavHostController, container: AppContainer) {
    val repository = container.penjualanRepository
    val panenRepository = container.panenRepository

    // Kembali ke halaman sebelumnya sambil membawa pesan berhasil
    fun kembaliDenganPesan(pesan: String) {
        nav.previousBackStackEntry?.savedStateHandle?.set(PESAN, pesan)
        nav.popBackStack()
    }

    composable(Routes.PENJUALAN) { entry ->
        val vm: PenjualanListViewModel = viewModel(
            factory = viewModelFactory { initializer { PenjualanListViewModel(repository, panenRepository) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        PenjualanListScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onTambah = { nav.navigate("penjualan_form?idPanen=$it") },
            onPilih = { nav.navigate("penjualan_detail/$it") },
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "penjualan_detail/{id}",
        arguments = listOf(navArgument("id") { type = NavType.IntType })
    ) { entry ->
        val id = entry.arguments?.getInt("id") ?: 0
        val vm: PenjualanDetailViewModel = viewModel(
            factory = viewModelFactory { initializer { PenjualanDetailViewModel(repository, id) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        PenjualanDetailScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onUbah = { nav.navigate("penjualan_form?id=$id") },
            onTerhapus = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "penjualan_form?id={id}&idPanen={idPanen}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            },
            navArgument("idPanen") {
                type = NavType.IntType
                defaultValue = -1
            }
        )
    ) { entry ->
        val id = entry.arguments?.getInt("id")?.takeIf { it > 0 }
        val idPanen = entry.arguments?.getInt("idPanen")?.takeIf { it > 0 }
        val vm: PenjualanFormViewModel = viewModel(
            factory = viewModelFactory {
                initializer { PenjualanFormViewModel(repository, panenRepository, id, idPanen) }
            }
        )
        PenjualanFormScreen(
            vm,
            onTersimpan = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }
}