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
import com.example.frontend.ui.petani.jurnal.JurnalDetailScreen
import com.example.frontend.ui.petani.jurnal.JurnalDetailViewModel
import com.example.frontend.ui.petani.jurnal.JurnalFormScreen
import com.example.frontend.ui.petani.jurnal.JurnalFormViewModel
import com.example.frontend.ui.petani.jurnal.JurnalListScreen
import com.example.frontend.ui.petani.jurnal.JurnalListViewModel

private const val PESAN = "pesan"

fun NavGraphBuilder.jurnalGraph(nav: NavHostController, container: AppContainer) {
    val repository = container.jurnalRepository
    val lahanRepository = container.lahanRepository

    // Kembali ke halaman sebelumnya sambil membawa pesan berhasil
    fun kembaliDenganPesan(pesan: String) {
        nav.previousBackStackEntry?.savedStateHandle?.set(PESAN, pesan)
        nav.popBackStack()
    }

    composable(Routes.JURNAL) { entry ->
        val vm: JurnalListViewModel = viewModel(
            factory = viewModelFactory { initializer { JurnalListViewModel(repository) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        JurnalListScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onTambah = { nav.navigate("jurnal_form") },
            onPilih = { nav.navigate("jurnal_detail/$it") },
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "jurnal_detail/{id}",
        arguments = listOf(navArgument("id") { type = NavType.IntType })
    ) { entry ->
        val id = entry.arguments?.getInt("id") ?: 0
        val vm: JurnalDetailViewModel = viewModel(
            factory = viewModelFactory { initializer { JurnalDetailViewModel(repository, id) } }
        )
        val pesan by entry.savedStateHandle
            .getStateFlow<String?>(PESAN, null)
            .collectAsStateWithLifecycle()

        JurnalDetailScreen(
            vm,
            pesan = pesan,
            onPesanTampil = { entry.savedStateHandle[PESAN] = null },
            onUbah = { nav.navigate("jurnal_form?id=$id") },
            onTerhapus = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "jurnal_form?id={id}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            }
        )
    ) { entry ->
        val id = entry.arguments?.getInt("id")?.takeIf { it > 0 }
        val vm: JurnalFormViewModel = viewModel(
            factory = viewModelFactory {
                initializer { JurnalFormViewModel(repository, lahanRepository, id) }
            }
        )
        JurnalFormScreen(
            vm,
            onTersimpan = ::kembaliDenganPesan,
            onKembali = { nav.popBackStack() }
        )
    }
}