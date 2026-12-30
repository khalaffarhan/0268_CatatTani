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
import com.example.frontend.ui.petani.tanaman.TanamanDetailScreen
import com.example.frontend.ui.petani.tanaman.TanamanDetailViewModel
import com.example.frontend.ui.petani.tanaman.TanamanFormScreen
import com.example.frontend.ui.petani.tanaman.TanamanFormViewModel
import com.example.frontend.ui.petani.tanaman.TanamanListScreen
import com.example.frontend.ui.petani.tanaman.TanamanListViewModel

private const val PESAN = "pesan"

fun NavGraphBuilder.tanamanGraph(nav: NavHostController, container: AppContainer) {
    val repository = container.tanamanRepository
    val lahanRepository = container.lahanRepository

    // Kembali ke halaman sebelumnya sambil membawa pesan berhasil
    fun kembaliDenganPesan(pesan: String) {
        nav.previousBackStackEntry?.savedStateHandle?.set(PESAN, pesan)
        nav.popBackStack()
    }

    composable(Routes.TANAMAN) { entry ->
        val vm: TanamanListViewModel = viewModel(
            factory = viewModelFactory { initializer { TanamanListViewModel(repository, lahanRepository) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        TanamanListScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onTambah = { nav.navigate("tanaman_form?idLahan=${it ?: -1}") },
            onPilih = { nav.navigate("tanaman_detail/$it") },
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "tanaman_detail/{id}",
        arguments = listOf(navArgument("id") { type = NavType.IntType })
    ) { entry ->
        val id = entry.arguments?.getInt("id") ?: 0
        val vm: TanamanDetailViewModel = viewModel(
            factory = viewModelFactory { initializer { TanamanDetailViewModel(repository, id) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        TanamanDetailScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onUbah = { nav.navigate("tanaman_form?id=$id") },
            onTerhapus = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "tanaman_form?id={id}&idLahan={idLahan}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            },
            navArgument("idLahan") {
                type = NavType.IntType
                defaultValue = -1
            }
        )
    ) { entry ->
        val id = entry.arguments?.getInt("id")?.takeIf { it > 0 }
        val idLahan = entry.arguments?.getInt("idLahan")?.takeIf { it > 0 }
        val vm: TanamanFormViewModel = viewModel(
            factory = viewModelFactory {
                initializer { TanamanFormViewModel(repository, lahanRepository, id, idLahan) }
            }
        )
        TanamanFormScreen(
            vm,
            onTersimpan = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }
}