package com.example.appprotocolos_eq014.repository

import com.example.appprotocolos_eq014.data.FakeUsuarioApi
import com.example.appprotocolos_eq014.util.Seguridad
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioRepositoryTest {

    @Test
    fun cambiarRol_enviaJefeYContrasenaCifradaComoRequiereElMicroservicio() = runBlocking {
        val api = FakeUsuarioApi()
        val repository = UsuarioRepository(api)

        repository.cambiarRol(
            idUsuario = 25L,
            rolCodigo = "TECNICO",
            idJefe = 7L,
            correoJefe = "respinoza@induztek.ejemplo",
            contrasena = "Induztek#2026"
        )

        val solicitud = requireNotNull(api.ultimaSolicitudCambioRol)
        assertEquals("TECNICO", solicitud.rol)
        assertEquals(7L, solicitud.jefeId)
        assertEquals(
            Seguridad.cifrarContrasena("respinoza@induztek.ejemplo", "Induztek#2026"),
            solicitud.contrasena
        )
    }

    @Test
    fun login_informaSiLaCuentaDebeCambiarLaClaveTemporal() = runBlocking {
        val api = FakeUsuarioApi()
        val repository = UsuarioRepository(api)

        assertFalse(repository.login("respinoza@induztek.ejemplo", "Induztek#2026").debeCambiarContrasena)
        api.debeCambiarContrasena = true
        assertTrue(repository.login("respinoza@induztek.ejemplo", "Kp7#mX4qR2").debeCambiarContrasena)
    }

    @Test
    fun cambiarContrasena_enviaLaClaveTemporalYLaNuevaCifradasConElCorreoDeAcceso() = runBlocking {
        val api = FakeUsuarioApi()
        val repository = UsuarioRepository(api)

        repository.cambiarContrasena(
            idUsuario = 25L,
            correo = "vmunoz@induztek.ejemplo",
            actual = "Kp7#mX4qR2",
            nueva = "MiClave#2026"
        )

        val (id, solicitud) = requireNotNull(api.ultimoCambioContrasena)
        assertEquals(25L, id)
        assertEquals(Seguridad.cifrarContrasena("vmunoz@induztek.ejemplo", "Kp7#mX4qR2"), solicitud.actual)
        assertEquals(Seguridad.cifrarContrasena("vmunoz@induztek.ejemplo", "MiClave#2026"), solicitud.nueva)
    }

    @Test
    fun cambiarPregunta_enviaLaContrasenaCifradaYDevuelveLaNuevaPregunta() = runBlocking {
        val api = FakeUsuarioApi()
        val repository = UsuarioRepository(api)

        val usuario = repository.cambiarPregunta(
            idUsuario = 1L,
            correo = "mgodoy@induztek.ejemplo",
            contrasenaActual = "Induztek#2026",
            pregunta = "¿Cuál es tu comida favorita?",
            respuesta = "  porotos "
        )

        val (id, solicitud) = requireNotNull(api.ultimoCambioPregunta)
        assertEquals(1L, id)
        assertEquals(Seguridad.cifrarContrasena("mgodoy@induztek.ejemplo", "Induztek#2026"), solicitud.contrasena)
        assertEquals("porotos", solicitud.respuesta)
        assertEquals("¿Cuál es tu comida favorita?", usuario.preguntaSeguridad)
    }
}
