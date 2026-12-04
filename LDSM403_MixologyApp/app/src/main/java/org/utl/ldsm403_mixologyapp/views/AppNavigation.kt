package org.utl.ldsm403_mixologyapp.views

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.utl.ldsm403_mixologyapp.data.coctel.CoctelViewModel
import org.utl.ldsm403_mixologyapp.data.usuario.UsuarioViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val usuarioViewModel: UsuarioViewModel = viewModel()
    val coctelViewModel: CoctelViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // 1. Inicio de sesión
        composable("login") {
            LoginScreen(
                usuarioViewModel = usuarioViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onRegistro = { navController.navigate("registro") },
                onOlvidePassword = { navController.navigate("recuperar") }
            )
        }

        composable("registro") {
            RegistroScreen(
                usuarioViewModel = usuarioViewModel,
                onRegistroExitoso = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("recuperar") {
            RecuperarScreen(
                usuarioViewModel = usuarioViewModel,
                onListo = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // 2. Menú principal
        composable("home") {
            HomeScreen(
                usuarioViewModel = usuarioViewModel,
                coctelViewModel = coctelViewModel,
                onBuscar = { navController.navigate("buscar") },
                onCategorias = { navController.navigate("categorias") },
                onFavoritos = { navController.navigate("favoritos") },
                onAbrirDetalle = { id -> navController.navigate("detalle/$id") },
                onCerrarSesion = {
                    usuarioViewModel.cerrarSesion()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        // 3. Buscador
        composable("buscar") {
            BuscarScreen(
                coctelViewModel = coctelViewModel,
                onAbrirDetalle = { id -> navController.navigate("detalle/$id") },
                onBack = { navController.popBackStack() }
            )
        }

        // 4. Categorías
        composable("categorias") {
            CategoriasScreen(
                coctelViewModel = coctelViewModel,
                onAbrirDetalle = { id -> navController.navigate("detalle/$id") },
                onBack = { navController.popBackStack() }
            )
        }

        // Favoritos guardados en la base de datos
        composable("favoritos") {
            FavoritosScreen(
                usuarioViewModel = usuarioViewModel,
                coctelViewModel = coctelViewModel,
                onAbrirDetalle = { id -> navController.navigate("detalle/$id") },
                onBack = { navController.popBackStack() }
            )
        }

        // 5. Detalle del cóctel
        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entrada ->
            val id = entrada.arguments?.getString("id") ?: ""
            DetalleScreen(
                id = id,
                usuarioViewModel = usuarioViewModel,
                coctelViewModel = coctelViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
