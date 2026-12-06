package com.example.appprotocolos_eq014.viewmodel

import com.example.appprotocolos_eq014.data.FakeUsuarioApi
import com.example.appprotocolos_eq014.model.uistate.CambioClavePendiente
import com.example.appprotocolos_eq014.model.uistate.MetodoRecuperacion
import com.example.appprotocolos_eq014.model.uistate.PasoRecuperacion
import com.example.appprotocolos_eq014.model.uistate.PreguntasSeguridad
import com.example.appprotocolos_eq014.repository.RegistroUsuarioRepository
import com.example.appprotocolos_eq014.repository.ResultadoRegistroUsuario
import com.example.appprotocolos_eq014.repository.SolicitudRegistroUsuario
import com.example.appprotocolos_eq014.repository.UsuarioRepository
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import com.example.appprotocolos_eq014.soporte.ReglaCorrutinas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CuentaViewModelsTest {

    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val api = FakeUsuarioApi()
    private val repository = UsuarioRepository(api)
    private var sesion: Pair<Long, String>? = null
    private val pregunta = PreguntasSeguridad.lista.first()
    private val pendiente = CambioClavePendiente(25, "vmunoz@induztek.ejemplo", "TECNICO", "Kp7#mX4qR2")

    private fun login() = LoginViewModel(repository) { id, rol -> sesion = id to rol }.apply {
        onCorreoCambia(" respinoza@induztek.ejemplo ")
        onContrasenaCambia("Induztek#2026")
    }

    @Test
    fun login_correctoGuardaLaSesion() {
        val viewModel = login()

        viewModel.onAlternarVisibilidad()
        viewModel.onIngresar()

        assertTrue(viewModel.uiState.value.loginExitoso)
        assertTrue(viewModel.uiState.value.contrasenaVisible)
        assertEquals(7L to "JEFE_TECNICO", sesion)
    }

    @Test
    fun login_conClaveTemporalPideCambiarlaSinAbrirLaSesion() {
        api.debeCambiarContrasena = true
        val viewModel = login()

        viewModel.onIngresar()

        assertNull(sesion)
        assertFalse(viewModel.uiState.value.loginExitoso)
        assertEquals("Induztek#2026", viewModel.uiState.value.cambioClavePendiente?.claveTemporal)
        viewModel.onCambioClaveCancelado()
        assertNull(viewModel.uiState.value.cambioClavePendiente)
        assertEquals("", viewModel.uiState.value.contrasena)
    }

    @Test
    fun login_incorrectoOInvalido() {
        api.fallas["login"] = DatosPrueba.errorApi("Correo o contraseña incorrectos", 401)
        val viewModel = login()
        viewModel.onIngresar()
        assertEquals("Correo o contraseña incorrectos", viewModel.uiState.value.errorContrasena)
        assertFalse(viewModel.uiState.value.isLoading)

        val invalido = LoginViewModel(repository) { _, _ -> }
        invalido.onCorreoCambia("correo")
        invalido.onIngresar()
        assertEquals("Correo inválido. Ejemplo: nombre@empresa.cl", invalido.uiState.value.errorCorreo)
        assertEquals(1, api.llamadas.count { it == "login" })
    }

    @Test
    fun cambiarClave_exitosoAbreLaSesion() {
        val viewModel = CambiarClaveViewModel(repository, pendiente) { id, rol -> sesion = id to rol }

        viewModel.onAlternarVisibilidad()
        viewModel.onNuevaCambia("MiClave#2026")
        viewModel.onConfirmacionCambia("MiClave#2026")
        viewModel.onGuardar()

        assertTrue(viewModel.uiState.value.cambioExitoso)
        assertTrue(viewModel.uiState.value.contrasenaVisible)
        assertEquals(25L to "TECNICO", sesion)
        assertEquals(25L, api.ultimoCambioContrasena?.first)
    }

    @Test
    fun cambiarClave_errorDelServidorNoAbreLaSesion() {
        api.fallas["cambiarContrasena"] = DatosPrueba.errorApi("La contraseña actual no es correcta", 401)
        val viewModel = CambiarClaveViewModel(repository, pendiente) { id, rol -> sesion = id to rol }

        viewModel.onNuevaCambia("MiClave#2026")
        viewModel.onConfirmacionCambia("")
        assertFalse(viewModel.validar())
        assertEquals("Repite la nueva contraseña", viewModel.uiState.value.errorConfirmacion)
        viewModel.onConfirmacionCambia("MiClave#2026")
        viewModel.onGuardar()

        assertEquals("La contraseña actual no es correcta", viewModel.uiState.value.errorGeneral)
        assertFalse(viewModel.uiState.value.cambioExitoso)
        assertNull(sesion)
    }

    private fun registroCompleto(repository: RegistroUsuarioRepository) = RegistroViewModel(repository).apply {
        onNombreCambia("Ana Torres Soto")
        onRutCambia("15.906.334-8")
        onTelefonoCambia("9 1234 5678")
        onCorreoCambia(" ana@gmail.com ")
        onPreguntaCambia(pregunta)
        onRespuestaCambia(" Pizza ")
    }

    @Test
    fun registro_exitosoMuestraElCorreoCreado() {
        val viewModel = registroCompleto(repository)

        viewModel.onAlternarRespuesta()
        viewModel.onRegistrar()
        viewModel.onNombreCambia("Otro nombre")

        assertEquals("atorres@induztek.ejemplo", viewModel.uiState.value.correoCreado)
        assertEquals("", viewModel.uiState.value.datos.nombre)
        assertEquals("159063348", api.ultimoRegistro?.rut)
        assertEquals("+56 9 1234 5678", api.ultimoRegistro?.telefono)
        assertEquals("Pizza", api.ultimoRegistro?.respuestaSeguridad)
    }

    @Test
    fun registro_conErrorDelServidorMarcaLosCampos() {
        val viewModel = registroCompleto(object : RegistroUsuarioRepository {
            override suspend fun registrar(solicitud: SolicitudRegistroUsuario): ResultadoRegistroUsuario =
                throw DatosPrueba.errorApi("Ya existe una cuenta con ese RUT", 409, mapOf("rut" to "RUT repetido"))
        })

        viewModel.onRegistrar()
        assertEquals("RUT repetido", viewModel.uiState.value.errores.rut)
        assertEquals("Ya existe una cuenta con ese RUT", viewModel.uiState.value.errorGeneral)
        assertNull(viewModel.uiState.value.correoCreado)

        viewModel.onTelefonoCambia("1")
        assertEquals("Ingresa un celular chileno: 9 1234 5678", viewModel.uiState.value.errores.telefono)
    }

    @Test
    fun recuperar_porCorreoEnviaVerificaYRestablece() {
        val viewModel = RecuperarViewModel(repository)

        viewModel.onCorreoCambia(" mgodoy@induztek.ejemplo ")
        viewModel.onEnviarCodigo()
        viewModel.onCodigoCambia("12a3456789")
        viewModel.onVerificarCodigo()
        viewModel.onAlternarVisibilidad()
        viewModel.onNuevaCambia("MiClave#2026")
        viewModel.onConfirmacionCambia("MiClave#2026")
        viewModel.onGuardarContrasena()

        assertEquals("Código enviado", viewModel.uiState.value.mensajeCodigo)
        assertEquals("123456", viewModel.uiState.value.codigo)
        assertEquals(PasoRecuperacion.LISTO, viewModel.uiState.value.paso)
        assertEquals("123456", api.ultimoRestablecimientoCodigo?.codigo)
    }

    @Test
    fun recuperar_porPreguntaVerificaYRestablece() {
        val viewModel = RecuperarViewModel(repository)

        viewModel.onMetodoCambia(MetodoRecuperacion.PREGUNTA)
        viewModel.onCorreoCambia("mgodoy@induztek.ejemplo")
        viewModel.onPreguntaCambia(pregunta)
        viewModel.onRespuestaCambia("firulais")
        viewModel.onVerificarPregunta()
        assertEquals(PasoRecuperacion.NUEVA_CONTRASENA, viewModel.uiState.value.paso)
        viewModel.onMetodoCambia(MetodoRecuperacion.CORREO)
        assertEquals(MetodoRecuperacion.PREGUNTA, viewModel.uiState.value.metodo)

        viewModel.onNuevaCambia("MiClave#2026")
        viewModel.onConfirmacionCambia("OtraClave#1")
        viewModel.onGuardarContrasena()
        assertEquals("Las contraseñas no coinciden", viewModel.uiState.value.errorConfirmacion)
        viewModel.onConfirmacionCambia("MiClave#2026")
        viewModel.onGuardarContrasena()

        assertEquals(PasoRecuperacion.LISTO, viewModel.uiState.value.paso)
        assertEquals(pregunta, api.ultimoRestablecimientoPregunta?.pregunta)
    }

    @Test
    fun recuperar_erroresDeValidacionYDelServidor() {
        api.fallas["solicitarCodigo"] = DatosPrueba.errorApi("Demasiados intentos", 429)
        api.fallas["verificarPregunta"] = DatosPrueba.errorApi("Los datos no coinciden", 400)
        val viewModel = RecuperarViewModel(repository)

        viewModel.onEnviarCodigo()
        assertEquals("Ingresa tu correo electrónico", viewModel.uiState.value.errorCorreo)
        viewModel.onCorreoCambia("mgodoy@induztek.ejemplo")
        viewModel.onEnviarCodigo()
        assertEquals("Demasiados intentos", viewModel.uiState.value.errorGeneral)
        viewModel.onVerificarCodigo()
        assertFalse(viewModel.uiState.value.codigoEnviado)

        viewModel.onMetodoCambia(MetodoRecuperacion.PREGUNTA)
        viewModel.onVerificarPregunta()
        assertEquals("Selecciona tu pregunta de seguridad", viewModel.uiState.value.errorPregunta)
        assertEquals("Ingresa tu respuesta", viewModel.uiState.value.errorRespuesta)
        viewModel.onPreguntaCambia(pregunta)
        viewModel.onRespuestaCambia("otra")
        viewModel.onVerificarPregunta()
        assertEquals("Los datos no coinciden", viewModel.uiState.value.errorGeneral)
        assertEquals(PasoRecuperacion.VERIFICAR, viewModel.uiState.value.paso)
    }

    @Test
    fun recuperar_codigoIncompletoIncorrectoYVencido() {
        val viewModel = RecuperarViewModel(repository)
        viewModel.onCorreoCambia("mgodoy@induztek.ejemplo")
        viewModel.onEnviarCodigo()

        viewModel.onCodigoCambia("12")
        viewModel.onVerificarCodigo()
        assertEquals("Ingresa los 6 dígitos del código", viewModel.uiState.value.errorCodigo)

        api.fallas["verificarCodigo"] = DatosPrueba.errorApi("El código no es válido", 400)
        viewModel.onCodigoCambia("000000")
        viewModel.onVerificarCodigo()
        assertEquals("El código no es válido", viewModel.uiState.value.errorCodigo)

        api.fallas.remove("verificarCodigo")
        api.fallas["restablecerConCodigo"] = DatosPrueba.errorApi("Vencido", 400)
        viewModel.onVerificarCodigo()
        viewModel.onNuevaCambia("MiClave#2026")
        viewModel.onConfirmacionCambia("MiClave#2026")
        viewModel.onGuardarContrasena()
        assertEquals("Vencido", viewModel.uiState.value.errorNueva)
        assertTrue(viewModel.uiState.value.codigoEnviado)
    }
}
