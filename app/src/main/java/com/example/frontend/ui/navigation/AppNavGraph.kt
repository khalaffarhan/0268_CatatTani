package com.example.frontend.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.frontend.di.AppContainer
import com.example.frontend.ui.auth.LoginScreen
import com.example.frontend.ui.auth.LoginViewModel
import com.example.frontend.ui.auth.RegisterScreen
import com.example.frontend.ui.auth.RegisterViewModel
import com.example.frontend.ui.penyuluh.home.BerandaPenyuluhScreen
import com.example.frontend.ui.petani.home.BerandaPetaniScreen
import com.example.frontend.ui.petani.penyuluh.PilihPenyuluhScreen
import com.example.frontend.ui.petani.penyuluh.PilihPenyuluhViewModel
import com.example.frontend.ui.profil.ProfilScreen
import com.example.frontend.ui.profil.ProfilViewModel
import com.example.frontend.ui.splash.SplashScreen
import com.example.frontend.ui.splash.SplashViewModel

@Composable
fun AppNavGraph(container: AppContainer) {
    val nav = rememberNavController()
    val auth = container.authRepository

    fun gantiSemua(tujuan: String) {
        nav.navigate(tujuan) {
            popUpTo(nav.graph.id) { inclusive = true }
        }
    }

    // Kembali ke Login saat token dihapus (REQ-11 dan REQ-12)
    val isLoggedIn by auth.isLoggedIn.collectAsStateWithLifecycle(initialValue = null)
    LaunchedEffect(isLoggedIn) {
        val sekarang = nav.currentDestination?.route
        val bebas = listOf(Routes.SPLASH, Routes.LOGIN, Routes.REGISTER)
        if (isLoggedIn == false && sekarang != null && sekarang !in bebas) {
            gantiSemua(Routes.LOGIN)
        }
    }

    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            val vm: SplashViewModel = viewModel(
                factory = viewModelFactory { initializer { SplashViewModel(auth) } }
            )
            SplashScreen(vm, onSelesai = { gantiSemua(Routes.beranda(it)) })
        }

        composable(Routes.LOGIN) {
            val vm: LoginViewModel = viewModel(
                factory = viewModelFactory { initializer { LoginViewModel(auth) } }
            )
            LoginScreen(
                vm,
                onBerhasil = { gantiSemua(Routes.beranda(it)) },
                onDaftar = { nav.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            val vm: RegisterViewModel = viewModel(
                factory = viewModelFactory { initializer { RegisterViewModel(auth) } }
            )
            RegisterScreen(vm, onKembali = { nav.popBackStack() })
        }

        composable(Routes.BERANDA_PETANI) {
            BerandaPetaniScreen(onMenu = { nav.navigate(it) })
        }

        composable(Routes.BERANDA_PENYULUH) {
            BerandaPenyuluhScreen(onMenu = { nav.navigate(it) })
        }

        composable(Routes.PROFIL) { entry ->
            val vm: ProfilViewModel = viewModel(
                factory = viewModelFactory { initializer { ProfilViewModel(auth) } }
            )
            ProfilScreen(
                vm,
                isPetani = entry.arguments?.getString("role") == "petani",
                onPilihPenyuluh = { nav.navigate(Routes.PILIH_PENYULUH) },
                onKembali = { nav.popBackStack() }
            )
        }

        composable(Routes.PILIH_PENYULUH) {
            val vm: PilihPenyuluhViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { PilihPenyuluhViewModel(container.penyuluhRepository) }
                }
            )
            PilihPenyuluhScreen(vm, onKembali = { nav.popBackStack() })
        }

        lahanGraph(nav, container)
        tanamanGraph(nav, container)
        panenGraph(nav, container)
        penjualanGraph(nav, container)
        jurnalGraph(nav, container)
        petaniBinaanGraph(nav, container)
    }
}