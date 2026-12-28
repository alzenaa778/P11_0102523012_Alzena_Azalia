package com.alzena.p11.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alzena.p11.data.device.FusedLocationRepository
import com.alzena.p11.data.session.SessionManager
import com.alzena.p11.ui.home.HomeScreen
import com.alzena.p11.ui.home.sampleBooks
import com.alzena.p11.ui.location.LocationScreen
import com.alzena.p11.ui.location.LocationViewModel
import com.alzena.p11.ui.login.LoginScreen

@Composable
fun AppNavigation() {
    val context = LocalContext.current.applicationContext
    val session = remember { SessionManager(context) }
    val navController = rememberNavController()
    val start = remember { if (session.username == null) "login" else "home" }

    NavHost(navController, startDestination = start) {
        composable("login") {
            LoginScreen { name ->
                session.login(name)
                navController.navigate("home") { popUpTo("login") { inclusive = true } }
            }
        }
        composable("home") {
            HomeScreen(
                username = session.username.orEmpty(),
                onBookClick = { navController.navigate("location/${it.id}") },
                onLogout = {
                    session.logout()
                    navController.navigate("login") { popUpTo("home") { inclusive = true } }
                }
            )
        }
        composable(
            route = "location/{bookId}",
            arguments = listOf(navArgument("bookId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("bookId")
            val book = sampleBooks.firstOrNull { it.id == id } ?: sampleBooks.first()
            val locationViewModel: LocationViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { LocationViewModel(FusedLocationRepository(context)) }
                }
            )
            LocationScreen(book, locationViewModel) { navController.popBackStack() }
        }
    }
}
