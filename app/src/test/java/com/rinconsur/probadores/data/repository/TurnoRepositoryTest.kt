package com.rinconsur.probadores.data.repository

import com.rinconsur.probadores.data.remote.CambiarEstadoTurnoRequest
import com.rinconsur.probadores.data.remote.CrearTurnoRequest
import com.rinconsur.probadores.data.remote.TurnoApi
import com.rinconsur.probadores.data.remote.TurnoResponse
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/** Repository: cómo se usa la API de turnos. La API se simula, no se usa internet ni backend. */
class TurnoRepositoryTest {

    private fun apiFalsa(
        crear: suspend (CrearTurnoRequest) -> TurnoResponse = { TODO() },
        listar: suspend (String?) -> List<TurnoResponse> = { emptyList() }
    ) = object : TurnoApi {
        override suspend fun crearTurno(request: CrearTurnoRequest) = crear(request)
        override suspend fun listarTurnos(estado: String?) = listar(estado)
        override suspend fun obtenerPorId(id: Long): TurnoResponse = TODO()
        override suspend fun atenderSiguiente(): TurnoResponse = TODO()
        override suspend fun cambiarEstado(id: Long, request: CambiarEstadoTurnoRequest): TurnoResponse = TODO()
    }

    @Test
    fun registrarTurno_exitoso_devuelveMensajeConElNumero() = runBlocking {
        var nombreEnviado = ""
        val repo = TurnoRepositoryImpl(apiFalsa(crear = { req ->
            nombreEnviado = req.nombreCliente
            TurnoResponse(1, "T-1001", req.nombreCliente, req.cantidadPrendas, req.esPreferente, "EN_ESPERA")
        }))

        val (exito, mensaje) = repo.registrarTurno("  Ana  ", 3, false)

        assertTrue(exito)
        assertEquals("¡Turno T-1001 registrado con éxito!", mensaje)
        assertEquals("Ana", nombreEnviado)
    }

    @Test
    fun registrarTurno_conflicto409_muestraElMensajeDelServidor() = runBlocking {
        val cuerpo = """{"message":"Ya tienes un turno activo en espera."}"""
            .toResponseBody("application/json".toMediaType())
        val repo = TurnoRepositoryImpl(apiFalsa(crear = {
            throw HttpException(Response.error<TurnoResponse>(409, cuerpo))
        }))

        val (exito, mensaje) = repo.registrarTurno("Ana", 3, false)

        assertFalse(exito)
        assertEquals("Ya tienes un turno activo en espera.", mensaje)
    }

    @Test
    fun registrarTurno_sinConexion_muestraMensajeGenerico() = runBlocking {
        val repo = TurnoRepositoryImpl(apiFalsa(crear = { throw IOException("sin red") }))

        val (exito, mensaje) = repo.registrarTurno("Ana", 3, false)

        assertFalse(exito)
        assertEquals("No se pudo conectar con el servidor", mensaje)
    }

    @Test
    fun obtenerTurnos_filaVaciaSeDiferenciaDeFalloDeRed() = runBlocking {
        val repoVacio = TurnoRepositoryImpl(apiFalsa(listar = { emptyList() }))
        val repoSinRed = TurnoRepositoryImpl(apiFalsa(listar = { throw IOException("sin red") }))

        assertEquals(emptyList<Any>(), repoVacio.obtenerTurnosPorEstadoONull())
        assertNull(repoSinRed.obtenerTurnosPorEstadoONull())
    }
}
