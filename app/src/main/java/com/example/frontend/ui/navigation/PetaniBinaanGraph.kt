package com.example.frontend.ui.navigation

import android.net.Uri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.frontend.di.AppContainer
import com.example.frontend.ui.penyuluh.binaan.DataPetaniScreen
import com.example.frontend.ui.penyuluh.binaan.DataPetaniViewModel
import com.example.frontend.ui.penyuluh.binaan.PetaniBinaanScreen
import com.example.frontend.ui.penyuluh.binaan.PetaniBinaanViewModel

fun NavGraphBuilder.petaniBinaanGraph(nav: NavHostController, container: AppContainer) {
    val repository = container.penyuluhRepository

    composable(Routes.PETANI_BINAAN) {
        val vm: PetaniBinaanViewModel = viewModel(
            factory = viewModelFactory { initializer { PetaniBinaanViewModel(repository) } }
        )
        PetaniBinaanScreen(
            vm,
            onPilih = { nav.navigate("data_petani/${it.id}?nama=${Uri.encode(it.nama)}") },
            onKembali = { nav.popBackStack() }
        )
    }

    composable(
        "data_petani/{id}?nama={nama}",
        arguments = listOf(
            navArgument("id") { type = NavType.IntType },
            navArgument("nama") {
                type = NavType.StringType
                defaultValue = ""
            }
        )
    ) { entry ->
        val id = entry.arguments?.getInt("id") ?: 0
        val nama = entry.arguments?.getString("nama").orEmpty()
        val vm: DataPetaniViewModel = viewModel(
            factory = viewModelFactory { initializer { DataPetaniViewModel(repository, id) } }
        )
        DataPetaniScreen(vm, namaPetani = nama, onKembali = { nav.popBackStack() })
    }
}