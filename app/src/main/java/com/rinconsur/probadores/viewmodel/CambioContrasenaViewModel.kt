package com.rinconsur.probadores.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rinconsur.probadores.data.repository.UsuarioRepository
import com.rinconsur.probadores.data.repository.UsuarioRepositoryImpl
import com.rinconsur.probadores.utils.SessionManager
import kotlinx.coroutines.launch

class CambioContrasenaViewModel @JvmOverloads constructor(
    application: Application,
    private val usuarioRepository: UsuarioRepository = UsuarioRepositoryImpl()
) : AndroidViewModel(application) {

    fun cambiarContrasena(
        username: String,
        actual: String,
        nueva: String,
        onResultado: (exito: Boolean, mensaje: String) -> Unit
    ) {
        viewModelScope.launch {
            val (exito, mensaje) = usuarioRepository.cambiarContrasena(username, actual, nueva)
            if (exito) SessionManager.marcarContrasenaCambiada(getApplication())
            onResultado(exito, mensaje)
        }
    }

    fun cerrarSesion() {
        SessionManager.cerrarSesionEmpleado(getApplication())
    }
}
