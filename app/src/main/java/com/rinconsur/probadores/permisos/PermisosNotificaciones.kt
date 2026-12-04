package com.rinconsur.probadores.permisos

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.rinconsur.probadores.utils.NotificationHelper

/**
 * Crea el canal de notificaciones y solicita el permiso en tiempo de ejecución
 * POST_NOTIFICATIONS (Android 13+ / API 33+) si aún no fue concedido.
 */
@Composable
fun SolicitarPermisoNotificaciones() {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            NotificationHelper.vibrar(context, 300L)
        }
    }

    LaunchedEffect(Unit) {
        NotificationHelper.crearCanalNotificaciones(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
