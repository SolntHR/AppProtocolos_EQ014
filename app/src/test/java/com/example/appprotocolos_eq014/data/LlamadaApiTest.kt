package com.example.appprotocolos_eq014.data

import com.example.appprotocolos_eq014.data.remote.ErrorApi
import com.example.appprotocolos_eq014.data.remote.SIN_CONEXION
import com.example.appprotocolos_eq014.data.remote.errorDesde
import com.example.appprotocolos_eq014.data.remote.listaApi
import com.example.appprotocolos_eq014.data.remote.llamarApi
import com.example.appprotocolos_eq014.data.remote.sinContenidoApi
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class LlamadaApiTest {

    private fun cuerpo(json: String) = json.toResponseBody("application/json".toMediaType())

    private fun <T> errorDe(bloque: suspend () -> T): ErrorApi = runBlocking {
        try {
            bloque()
            fail("Se esperaba un ErrorApi")
            throw IllegalStateException()
        } catch (e: ErrorApi) {
            e
        }
    }

    @Test
    fun llamarApi_devuelveElResultadoCuandoTodoSaleBien() = runBlocking {
        assertEquals("ok", llamarApi { "ok" })
    }

    @Test
    fun llamarApi_traduceErroresHttpConexionYDatos() {
        val http = errorDe {
            llamarApi<String> { throw HttpException(Response.error<String>(409, cuerpo("{\"mensaje\":\"Ya existe\"}"))) }
        }
        assertEquals("Ya existe", http.message)
        assertEquals(409, http.codigo)

        val conexion = errorDe { llamarApi<String> { throw IOException("sin red") } }
        assertEquals(SIN_CONEXION, conexion.message)

        val datos = errorDe { llamarApi<String> { throw JsonParseException("malo") } }
        assertEquals("El servidor respondió con datos inesperados", datos.message)
    }

    @Test
    fun listaYSinContenido_revisanElCodigoDeRespuesta() = runBlocking {
        assertEquals(listOf(1, 2), listaApi { Response.success(listOf(1, 2)) })
        assertTrue(listaApi { Response.success<List<Int>>(null) }.isEmpty())
        sinContenidoApi { Response.success(Unit) }

        val lista = errorDe { listaApi { Response.error<List<Int>>(404, cuerpo("{\"mensaje\":\"No existe\"}")) } }
        assertEquals("No existe", lista.message)
        val vacio = errorDe { sinContenidoApi { Response.error<Unit>(403, cuerpo("{\"mensaje\":\"Sin permiso\"}")) } }
        assertEquals(403, vacio.codigo)
    }

    @Test
    fun errorDesde_priorizaCamposLuegoMensajeYLuegoGenerico() {
        val conCampos = errorDesde(400, "{\"mensaje\":\"Datos inválidos\",\"campos\":{\"rut\":\"RUT inválido\",\"nombre\":\"Falta\"}}")
        assertEquals("RUT inválido\nFalta", conCampos.message)
        assertEquals("RUT inválido", conCampos.campos["rut"])
        assertEquals("Solo mensaje", errorDesde(400, "{\"mensaje\":\"Solo mensaje\"}").message)
        assertEquals("El servicio no está disponible en este momento. Inténtalo más tarde.", errorDesde(500, "no es json").message)
        assertEquals("El servicio no está disponible en este momento. Inténtalo más tarde.", errorDesde(500, null).message)
    }
}
