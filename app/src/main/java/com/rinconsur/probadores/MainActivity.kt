package com.rinconsur.probadores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rinconsur.probadores.navigation.AppNavigation
import com.rinconsur.probadores.navigation.Rutas
import com.rinconsur.probadores.navigation.irALogin
import com.rinconsur.probadores.ui.theme.RetailDarkNavy
import com.rinconsur.probadores.ui.theme.RinconSurTheme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RinconSurTheme {
                val navController = rememberNavController()
                // true solo al abrir la app: permite reingresar solo al turno activo recordado
                var reingresoPendiente by rememberSaveable { mutableStateOf(true) }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val showLogoutButton = (currentRoute?.startsWith(Rutas.ASISTENTE) == true) || (currentRoute?.startsWith(Rutas.ADMIN) == true)

                Scaffold(
                    topBar = {
                        // El login tiene su propia cabecera centrada: se oculta la barra estándar
                        if (currentRoute != null && currentRoute != Rutas.LOGIN) TopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.app_logo),
                                        contentDescription = "Logo Rincón Sur Probadores",
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .size(34.dp)
                                    )
                                    Text(
                                        text = "Rincón Sur Probadores",
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = RetailDarkNavy,
                                titleContentColor = Color.White,
                                actionIconContentColor = Color.White
                            ),
                            actions = {
                                if (showLogoutButton) {
                                    IconButton(
                                        onClick = {
                                            navController.irALogin()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                            contentDescription = "Cerrar Sesión"
                                        )
                                    }
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    AppNavigation(
                        navController = navController,
                        reingresoPendiente = reingresoPendiente,
                        onReingresoConsumido = { reingresoPendiente = false },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
