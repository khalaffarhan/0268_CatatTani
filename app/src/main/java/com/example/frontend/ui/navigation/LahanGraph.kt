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
import com.example.frontend.ui.petani.lahan.LahanDetailScreen
import com.example.frontend.ui.petani.lahan.LahanDetailViewModel
import com.example.frontend.ui.petani.lahan.LahanFormScreen
import com.example.frontend.ui.petani.lahan.LahanFormViewModel
import com.example.frontend.ui.petani.lahan.LahanListScreen
import com.example.frontend.ui.petani.lahan.LahanListViewModel

private const val PESAN = "pesan"

fun NavGraphBuilder.lahanGraph(nav: NavHostController, container: AppContainer) {
    val repository = container.lahanRepository

    // Kembali ke halaman sebelumnya sambil membawa pesan berhasil
    fun kembaliDenganPesan(pesan: String) {
        nav.previousBackStackEntry?.savedStateHandle?.set(PESAN, pesan)
        nav.popBackStack()
    }

    composable(Routes.LAHAN) { entry ->
        val vm: LahanListViewModel = viewModel(
            factory = viewModelFactory { initializer { LahanListViewModel(repository) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        LahanListScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onTambah = { nav.navigate("lahan_form") },
            onPilih = { nav.navigate("lahan_detail/$it") },
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "lahan_detail/{id}",
        arguments = listOf(navArgument("id") { type = NavType.IntType })
    ) { entry ->
        val id = entry.arguments?.getInt("id") ?: 0
        val vm: LahanDetailViewModel = viewModel(
            factory = viewModelFactory { initializer { LahanDetailViewModel(repository, id) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        LahanDetailScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onUbah = { nav.navigate("lahan_form?id=$id") },
            onTerhapus = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "lahan_form?id={id}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            }
        )
    ) { entry ->
        val id = entry.arguments?.getInt("id")?.takeIf { it > 0 }
        val vm: LahanFormViewModel = viewModel(
            factory = viewModelFactory { initializer { LahanFormViewModel(repository, id) } }
        )
        LahanFormScreen(
            vm,
            onTersimpan = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }
}