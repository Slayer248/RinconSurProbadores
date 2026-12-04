package com.rinconsur.probadores.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rinconsur.probadores.ui.admin.AdminScreen
import com.rinconsur.probadores.ui.asistente.AsistenteScreen
import com.rinconsur.probadores.ui.auth.AvisoCambioContrasena
import com.rinconsur.probadores.ui.auth.LoginScreen
import com.rinconsur.probadores.ui.cliente.ClienteScreen

/** Vuelve al login limpiando la pila de navegación. */
fun NavHostController.irALogin() {
    navigate(Rutas.LOGIN) { popUpTo(Rutas.LOGIN) { inclusive = true } }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    reingresoPendiente: Boolean,
    onReingresoConsumido: () -> Unit,
    modifier: Modifier = Modifier
) {
    val argUsername = listOf(navArgument(Rutas.ARG_USERNAME) { type = NavType.StringType })

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        modifier = modifier
    ) {
        composable(Rutas.LOGIN) {
            LoginScreen(
                onNavigateToCliente = { username ->
                    onReingresoConsumido()
                    navController.navigate(Rutas.cliente(username))
                },
                onNavigateToAsistente = { username ->
                    onReingresoConsumido()
                    navController.navigate(Rutas.asistente(username))
                },
                onNavigateToAdmin = { username ->
                    onReingresoConsumido()
                    navController.navigate(Rutas.admin(username))
                },
                autoReingresoPendiente = reingresoPendiente,
                onAutoReingresoConsumido = onReingresoConsumido
            )
        }

        composable(Rutas.CLIENTE_PATRON, arguments = argUsername) { entry ->
            val username = entry.arguments?.getString(Rutas.ARG_USERNAME) ?: "Cliente"
            ClienteScreen(
                username = username,
                onNavigateToLogin = { navController.irALogin() }
            )
        }

        composable(Rutas.ASISTENTE_PATRON, arguments = argUsername) { entry ->
            val username = entry.arguments?.getString(Rutas.ARG_USERNAME) ?: "Asistente"
            AsistenteScreen(username = username)
            AvisoCambioContrasena(
                username = username,
                onCerrarSesion = { navController.irALogin() }
            )
        }

        composable(Rutas.ADMIN_PATRON, arguments = argUsername) { entry ->
            val username = entry.arguments?.getString(Rutas.ARG_USERNAME) ?: "Admin"
            AdminScreen(username = username)
            AvisoCambioContrasena(
                username = username,
                onCerrarSesion = { navController.irALogin() }
            )
        }
    }
}
