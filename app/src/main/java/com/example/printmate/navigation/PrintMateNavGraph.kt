package com.example.printmate.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.printmate.data.local.SessionManager
import com.example.printmate.data.remote.RetrofitClient
import com.example.printmate.data.repository.AuthRepository
import com.example.printmate.data.repository.BahanBakuRepository
import com.example.printmate.data.repository.KategoriRepository
import com.example.printmate.data.repository.PelangganRepository
import com.example.printmate.data.repository.PesananRepository
import com.example.printmate.data.repository.ProdukRepository
import com.example.printmate.screen.*
import com.example.printmate.viewmodel.AuthViewModel
import com.example.printmate.viewmodel.BahanBakuViewModel
import com.example.printmate.viewmodel.KategoriViewModel
import com.example.printmate.viewmodel.PelangganViewModel
import com.example.printmate.viewmodel.PesananViewModel
import com.example.printmate.viewmodel.ProdukViewModel

@Composable
fun PrintMateNavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val authApiService = remember { RetrofitClient.createAuthService(sessionManager) }
    val apiService = remember { RetrofitClient.createApiService(sessionManager) }

    val authRepository = remember { AuthRepository(authApiService, sessionManager) }
    val kategoriRepository = remember { KategoriRepository(apiService) }
    val bahanBakuRepository = remember { BahanBakuRepository(apiService) }
    val produkRepository = remember { ProdukRepository(apiService) }
    val pelangganRepository = remember { PelangganRepository(apiService) }
    val pesananRepository = remember { PesananRepository(apiService) }

    val startDestination = if (sessionManager.isLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(navController = navController, startDestination = startDestination) {
        // --- AUTH ---
        composable(Screen.Login.route) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.provideFactory(authRepository)
            )
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.provideFactory(authRepository)
            )
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    Toast.makeText(context, "Registrasi berhasil. Silakan login.", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.provideFactory(authRepository)
            )
            HomeScreen(
                userName = sessionManager.getUserName(),
                onNavigateToCategories = { navController.navigate(Screen.Categories.route) },
                onNavigateToRawMaterials = { navController.navigate(Screen.RawMaterials.route) },
                onNavigateToProducts = { navController.navigate(Screen.Products.route) },
                onNavigateToCustomers = { navController.navigate(Screen.Customers.route) },
                onNavigateToOrders = { navController.navigate(Screen.Orders.route) },
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        // --- KATEGORI ---
        composable(Screen.Categories.route) {
            val kategoriViewModel: KategoriViewModel = viewModel(
                factory = KategoriViewModel.provideFactory(kategoriRepository)
            )
            KategoriListScreen(
                viewModel = kategoriViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { kategori ->
                    navController.navigate(Screen.CategoryForm.createRoute(kategori?.idKategori))
                }
            )
        }

        composable(
            route = Screen.CategoryForm.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { backStackEntry ->
            val kategoriViewModel: KategoriViewModel = viewModel(
                factory = KategoriViewModel.provideFactory(kategoriRepository)
            )
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            KategoriFormScreen(
                viewModel = kategoriViewModel,
                kategoriId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- BAHAN BAKU ---
        composable(Screen.RawMaterials.route) {
            val bahanBakuViewModel: BahanBakuViewModel = viewModel(
                factory = BahanBakuViewModel.provideFactory(bahanBakuRepository)
            )
            BahanBakuListScreen(
                viewModel = bahanBakuViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { bahan ->
                    navController.navigate(Screen.RawMaterialForm.createRoute(bahan?.idBahanBaku))
                }
            )
        }

        composable(
            route = Screen.RawMaterialForm.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { backStackEntry ->
            val bahanBakuViewModel: BahanBakuViewModel = viewModel(
                factory = BahanBakuViewModel.provideFactory(bahanBakuRepository))
        }
    }
}