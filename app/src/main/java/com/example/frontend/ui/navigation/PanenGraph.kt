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
import com.example.frontend.ui.petani.panen.PanenDetailScreen
import com.example.frontend.ui.petani.panen.PanenDetailViewModel
import com.example.frontend.ui.petani.panen.PanenFormScreen
import com.example.frontend.ui.petani.panen.PanenFormViewModel
import com.example.frontend.ui.petani.panen.PanenListScreen
import com.example.frontend.ui.petani.panen.PanenListViewModel

private const val PESAN = "pesan"

fun NavGraphBuilder.panenGraph(nav: NavHostController, container: AppContainer) {
    val repository = container.panenRepository
    val tanamanRepository = container.tanamanRepository

    // Kembali ke halaman sebelumnya sambil membawa pesan berhasil
    fun kembaliDenganPesan(pesan: String) {
        nav.previousBackStackEntry?.savedStateHandle?.set(PESAN, pesan)
        nav.popBackStack()
    }

    composable(Routes.PANEN) { entry ->
        val vm: PanenListViewModel = viewModel(
            factory = viewModelFactory { initializer { PanenListViewModel(repository, tanamanRepository) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        PanenListScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onTambah = { nav.navigate("panen_form?idTanaman=$it") },
            onPilih = { nav.navigate("panen_detail/$it") },
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "panen_detail/{id}",
        arguments = listOf(navArgument("id") { type = NavType.IntType })
    ) { entry ->
        val id = entry.arguments?.getInt("id") ?: 0
        val vm: PanenDetailViewModel = viewModel(
            factory = viewModelFactory { initializer { PanenDetailViewModel(repository, id) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        PanenDetailScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onUbah = { nav.navigate("panen_form?id=$id") },
            onTerhapus = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "panen_form?id={id}&idTanaman={idTanaman}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            },
            navArgument("idTanaman") {
                type = NavType.IntType
                defaultValue = -1
            }
        )
    ) { entry ->
        val id = entry.arguments?.getInt("id")?.takeIf { it > 0 }
        val idTanaman = entry.arguments?.getInt("idTanaman")?.takeIf { it > 0 }
        val vm: PanenFormViewModel = viewModel(
            factory = viewModelFactory {
                initializer { PanenFormViewModel(repository, tanamanRepository, id, idTanaman) }
            }
        )
        PanenFormScreen(
            vm,
            onTersimpan = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }
}