package com.rinconsur.probadores.navigation

/** Rutas de navegación de la app. */
object Rutas {
    const val LOGIN = "login"
    const val CLIENTE = "cliente"
    const val ASISTENTE = "asistente"
    const val ADMIN = "admin"
    const val ARG_USERNAME = "username"

    const val CLIENTE_PATRON = "$CLIENTE/{$ARG_USERNAME}"
    const val ASISTENTE_PATRON = "$ASISTENTE/{$ARG_USERNAME}"
    const val ADMIN_PATRON = "$ADMIN/{$ARG_USERNAME}"

    fun cliente(username: String) = "$CLIENTE/$username"
    fun asistente(username: String) = "$ASISTENTE/$username"
    fun admin(username: String) = "$ADMIN/$username"
}
