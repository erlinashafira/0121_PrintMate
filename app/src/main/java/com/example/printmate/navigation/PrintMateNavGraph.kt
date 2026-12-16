package com.example.printmate.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
import com.example.printmate.data.repository.ProdukRepository
import com.example.printmate.screen.*
import com.example.printmate.viewmodel.AuthViewModel
import com.example.printmate.viewmodel.BahanBakuViewModel
import com.example.printmate.viewmodel.KategoriViewModel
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

    val startDestination = if (sessionManager.isLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(navController = navController, startDestination = startDestination) {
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
                factory = BahanBakuViewModel.provideFactory(bahanBakuRepository)
            )
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            BahanBakuFormScreen(
                viewModel = bahanBakuViewModel,
                bahanBakuId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- PRODUK ---
        composable(Screen.Products.route) {
            val produkViewModel: ProdukViewModel = viewModel(
                factory = ProdukViewModel.provideFactory(
                    produkRepository,
                    kategoriRepository,
                    bahanBakuRepository
                )
            )
            ProdukListScreen(
                viewModel = produkViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { produk ->
                    navController.navigate(Screen.ProductForm.createRoute(produk?.idProduk))
                }
            )
        }

        composable(
            route = Screen.ProductForm.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { backStackEntry ->
            val produkViewModel: ProdukViewModel = viewModel(
                factory = ProdukViewModel.provideFactory(
                    produkRepository,
                    kategoriRepository,
                    bahanBakuRepository
                )
            )
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            ProdukFormScreen(
                viewModel = produkViewModel,
                produkId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Customers.route) {
            ComingSoonScreen("Kelola Pelanggan", onBack = { navController.popBackStack() })
        }
        composable(Screen.Orders.route) {
            ComingSoonScreen("Kelola Pesanan", onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun ComingSoonScreen(title: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Modul ini akan dikerjakan setelah Produk.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack) {
            Text("Kembali")
        }
    }
}
