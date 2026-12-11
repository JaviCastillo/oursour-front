package com.example.oursour.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.oursour.view.*
import com.example.oursour.viewmodel.AdminViewModel
import com.example.oursour.viewmodel.AuthViewModel
import com.example.oursour.viewmodel.ConsumidorViewModel

object Rutas {
    const val LOGIN = "login"
    const val INGREDIENTES = "ingredientes"
    const val RECETAS = "recetas"
    const val DETALLE = "detalle"
    const val CARRITO = "carrito"
    const val ADMIN_HOME = "admin_home"
    const val ADMIN_PEDIDOS = "admin_pedidos"
    const val ADMIN_PRODUCTOS = "admin_productos"
    const val ADMIN_USUARIOS = "admin_usuarios"
    const val ADMIN_INGREDIENTES = "admin_ingredientes"
    const val ADMIN_RECETAS = "admin_recetas"
    const val ADMIN_METRICAS = "admin_metricas"

}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val authVm: AuthViewModel = viewModel()
    val consumidorVm: ConsumidorViewModel = viewModel()
    val adminVm: AdminViewModel = viewModel()

    val cerrarSesion = {
        authVm.cerrarSesion()
        consumidorVm.reiniciar()
        nav.navigate(Rutas.LOGIN) { popUpTo(Rutas.LOGIN) { inclusive = true } }
    }

    NavHost(navController = nav, startDestination = Rutas.LOGIN) {

        composable(Rutas.LOGIN) {
            LoginScreen(authVm) { usuario ->
                consumidorVm.usuarioId = usuario.id
                val destino = if (usuario.rol == "ADMIN") Rutas.ADMIN_HOME else Rutas.INGREDIENTES
                nav.navigate(destino) { popUpTo(Rutas.LOGIN) { inclusive = true } }
            }
        }

        // ----- Consumidor final -----
        composable(Rutas.INGREDIENTES) {
            IngredientesScreen(
                vm = consumidorVm,
                onVerRecetas = { nav.navigate(Rutas.RECETAS) },
                onCarrito = { nav.navigate(Rutas.CARRITO) },
                onCerrarSesion = cerrarSesion
            )
        }
        composable(Rutas.RECETAS) {
            RecetasScreen(
                vm = consumidorVm,
                onAbrir = { nav.navigate(Rutas.DETALLE) },
                onVolver = { nav.popBackStack() },
                onCarrito = { nav.navigate(Rutas.CARRITO) }
            )
        }
        composable(Rutas.DETALLE) {
            RecetaDetalleScreen(
                vm = consumidorVm,
                onVolver = { nav.popBackStack() },
                onCarrito = { nav.navigate(Rutas.CARRITO) }
            )
        }
        composable(Rutas.CARRITO) {
            CarritoScreen(
                vm = consumidorVm,
                onVolver = { nav.popBackStack() },
                onConfirmado = {
                    nav.navigate(Rutas.INGREDIENTES) { popUpTo(Rutas.INGREDIENTES) { inclusive = true } }
                }
            )
        }

        // ----- Administrador -----

        composable(Rutas.ADMIN_HOME) {
            AdminHomeScreen(
                vm = adminVm,
                onNavigate = { ruta : String -> nav.navigate(ruta) },  //
                onCerrarSesion = cerrarSesion
            )
        }

        composable(Rutas.ADMIN_PRODUCTOS) {
            AdminProductosScreen(
                vm = adminVm,
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.ADMIN_METRICAS) {
            AdminMetricasScreen(
                vm = adminVm,
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.ADMIN_PEDIDOS) {
            AdminPedidosScreen(
                vm = adminVm,
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.ADMIN_USUARIOS) {
            AdminUsuariosScreen(
                vm = adminVm,
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.ADMIN_INGREDIENTES) {
            AdminIngredientesScreen(
                vm = adminVm,
                onVolver = { nav.popBackStack() }
            )
        }

        composable(Rutas.ADMIN_RECETAS) {
            AdminRecetasScreen(
                vm = adminVm,
                onVolver = { nav.popBackStack() }
            )
        }

    }
}