package com.example.appprotocolos_eq014.viewmodel

import com.example.appprotocolos_eq014.R
import com.example.appprotocolos_eq014.data.FakeUsuarioApi
import com.example.appprotocolos_eq014.model.uistate.FiltroRolUsuario
import com.example.appprotocolos_eq014.model.uistate.PestanaUsuarios
import com.example.appprotocolos_eq014.model.uistate.PreguntasSeguridad
import com.example.appprotocolos_eq014.model.uistate.RolPersonal
import com.example.appprotocolos_eq014.repository.UsuarioRepository
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import com.example.appprotocolos_eq014.soporte.FotosFalsas
import com.example.appprotocolos_eq014.soporte.ReglaCorrutinas
import com.example.appprotocolos_eq014.soporte.SesionFalsa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class UsuariosViewModelsTest {

    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val api = FakeUsuarioApi()
    private val repository = UsuarioRepository(api)
    private val jefe = DatosPrueba.usuarioResponse(id = 7, rolCodigo = "JEFE_TECNICO", nombre = "Ricardo Espinoza Lagos")
    private val tecnico = DatosPrueba.usuarioResponse(id = 1, rolCodigo = "TECNICO", nombre = "Matías Godoy Herrera")
    private val pendiente = DatosPrueba.usuarioResponse(id = 3, rolCodigo = "SIN_ASIGNAR", nombre = "Ana Torres")
    private val cliente = DatosPrueba.usuarioResponse(id = 8, rolCodigo = "CLIENTE", nombre = "Envasadora del Pacífico S.A.")
        .copy(contactoNombre = "Marcela Fuentes", contactoCargo = "Jefa de Mantenimiento", giro = "Agroindustria")

    init {
        api.usuarios = listOf(jefe, tecnico, pendiente, cliente)
    }

    @Test
    fun editarPerfil_jefeEditaSusDatos() {
        val viewModel = EditarPerfilViewModel(SesionFalsa(7, "JEFE_TECNICO"), repository)
        assertTrue(viewModel.uiState.value.puedeEditarDatosProtegidos)
        assertEquals("Ricardo Espinoza Lagos", viewModel.uiState.value.nombre)

        viewModel.onNombreCambia(" ")
        viewModel.onRutCambia("1-0")
        viewModel.onTelefonoCambia("123")
        viewModel.onGuardar()
        assertEquals("El nombre es obligatorio", viewModel.uiState.value.errorNombre)
        assertEquals("Teléfono inválido. Ej: 912345678", viewModel.uiState.value.errorTelefono)
        assertFalse(viewModel.uiState.value.guardadoExitoso)

        viewModel.onNombreCambia("Ricardo Espinoza")
        viewModel.onRutCambia("13.871.905-7")
        viewModel.onTelefonoCambia("912345678")
        viewModel.onGuardar()
        assertTrue(viewModel.uiState.value.guardadoExitoso)
        assertEquals("+56 9 1234 5678", api.ultimaActualizacion?.telefono)
    }

    @Test
    fun editarPerfil_clienteYErrores() {
        val viewModel = EditarPerfilViewModel(SesionFalsa(8, "CLIENTE"), repository)
        assertTrue(viewModel.uiState.value.esCliente)
        assertEquals("Marcela Fuentes", viewModel.uiState.value.nombre)
        assertEquals("Envasadora del Pacífico S.A.", viewModel.uiState.value.empresa)

        viewModel.onCargoCambia("Gerenta")
        api.fallas["actualizar"] = DatosPrueba.errorApi("Sin conexión")
        viewModel.onGuardar()
        assertEquals("Sin conexión", viewModel.uiState.value.errorGeneral)

        api.fallas["obtener"] = DatosPrueba.errorApi("No disponible")
        val sinDatos = EditarPerfilViewModel(SesionFalsa(8, "CLIENTE"), repository)
        assertEquals("No disponible", sinDatos.uiState.value.errorGeneral)
    }

    @Test
    fun editarPerfil_preguntaDeSeguridad() {
        val viewModel = EditarPerfilViewModel(SesionFalsa(1, "TECNICO"), repository)
        viewModel.onPreguntaSeguridadCambia("¿Otra?")
        viewModel.onGuardarPregunta()
        assertEquals("Selecciona una pregunta de seguridad", viewModel.uiState.value.errorPregunta)
        assertEquals("Ingresa tu contraseña actual para confirmar", viewModel.uiState.value.errorContrasenaActual)

        val pregunta = PreguntasSeguridad.lista[2]
        viewModel.onPreguntaSeguridadCambia(pregunta)
        viewModel.onRespuestaSeguridadCambia(" Porotos ")
        viewModel.onAlternarRespuesta()
        viewModel.onContrasenaActualCambia("Induztek#2026")
        viewModel.onAlternarContrasenaActual()
        api.fallas["cambiarPregunta"] = DatosPrueba.errorApi("La contraseña no es correcta", 401)
        viewModel.onGuardarPregunta()
        assertEquals("La contraseña no es correcta", viewModel.uiState.value.errorContrasenaActual)

        api.fallas["cambiarPregunta"] = DatosPrueba.errorApi("Demasiados intentos", 429)
        viewModel.onGuardarPregunta()
        assertEquals("Demasiados intentos", viewModel.uiState.value.errorSeguridad)

        api.fallas.remove("cambiarPregunta")
        viewModel.onGuardarPregunta()
        assertEquals("Pregunta de seguridad actualizada", viewModel.uiState.value.mensajeSeguridad)
        assertEquals(pregunta, viewModel.uiState.value.preguntaActual)
        assertEquals("", viewModel.uiState.value.contrasenaActual)
        assertEquals("Porotos", api.ultimoCambioPregunta?.second?.respuesta)
        assertTrue(viewModel.uiState.value.respuestaVisible)
        assertTrue(viewModel.uiState.value.contrasenaVisible)
    }

    @Test
    fun fichaUsuario_jefeCreaUnCliente() {
        val viewModel = FichaUsuarioViewModel(repository, FichaUsuarioViewModel.NUEVO, 7)

        viewModel.onGuardar()
        assertEquals("El nombre es obligatorio", viewModel.uiState.value.errorNombre)
        assertEquals("Ingresa tu correo electrónico", viewModel.uiState.value.errorCorreo)

        viewModel.onTipoCambia(true)
        viewModel.onNombreCambia("Luis Vera")
        viewModel.onRutCambia("15906334-8")
        viewModel.onEmpresaCambia("Minera Sur SpA")
        viewModel.onCargoCambia("Gerente")
        viewModel.onTelefonoCambia("911112222")
        viewModel.onCorreoCambia(" contacto@minerasur.cl ")
        viewModel.onGuardar()

        assertTrue(viewModel.uiState.value.guardadoExitoso)
        assertEquals("CLIENTE", api.ultimaCreacion?.rol)
        assertEquals("Minera Sur SpA", api.ultimaCreacion?.nombre)
        assertEquals("Luis Vera", api.ultimaCreacion?.contactoNombre)
    }

    @Test
    fun fichaUsuario_jefeCreaPersonalYElServidorRechazaElCorreo() {
        api.fallas["crear"] = DatosPrueba.errorApi("Ya existe", 409, mapOf("correoPersonal" to "Correo repetido"))
        val viewModel = FichaUsuarioViewModel(repository, FichaUsuarioViewModel.NUEVO, 7)

        viewModel.onRolCambia(RolPersonal.INGENIERO)
        viewModel.onNombreCambia("Pedro Rojas")
        viewModel.onRutCambia("15906334-8")
        viewModel.onTelefonoCambia("911112222")
        viewModel.onCorreoCambia("pedro@gmail.com")
        viewModel.onGuardar()

        assertEquals("Correo repetido", viewModel.uiState.value.errorCorreo)
        assertEquals("Ya existe", viewModel.uiState.value.errorGeneral)
        assertTrue(api.llamadas.contains("crear"))
        assertFalse(viewModel.uiState.value.guardadoExitoso)
    }

    @Test
    fun fichaUsuario_cambioDeRolPideLaContrasenaDelJefe() {
        val viewModel = FichaUsuarioViewModel(repository, 1, 7)
        assertEquals("Matías Godoy Herrera", viewModel.uiState.value.nombre)
        assertEquals(RolPersonal.TECNICO, viewModel.uiState.value.rolOriginal)

        viewModel.onRolCambia(RolPersonal.INGENIERO)
        viewModel.onGuardar()
        assertTrue(viewModel.uiState.value.pedirContrasena)
        viewModel.onCancelarContrasena()
        assertFalse(viewModel.uiState.value.pedirContrasena)

        viewModel.onGuardar()
        viewModel.onConfirmarContrasena()
        assertEquals("Ingresa tu contraseña", viewModel.uiState.value.errorContrasenaJefe)

        api.fallas["cambiarRol"] = DatosPrueba.errorApi("La contraseña no es correcta", 401)
        viewModel.onContrasenaJefeCambia("otra")
        viewModel.onConfirmarContrasena()
        assertEquals("La contraseña no es correcta", viewModel.uiState.value.errorContrasenaJefe)
        assertTrue(viewModel.uiState.value.pedirContrasena)

        api.fallas.remove("cambiarRol")
        viewModel.onContrasenaJefeCambia("Induztek#2026")
        viewModel.onConfirmarContrasena()
        assertTrue(viewModel.uiState.value.guardadoExitoso)
        assertEquals("INGENIERO", api.ultimaSolicitudCambioRol?.rol)
        assertEquals(7L, api.ultimaSolicitudCambioRol?.jefeId)
    }

    @Test
    fun fichaUsuario_cuentaPendienteYClienteExistente() {
        val conPendiente = FichaUsuarioViewModel(repository, 3, 7)
        assertTrue(conPendiente.uiState.value.pendiente)
        conPendiente.onTipoCambia(true)
        assertTrue(conPendiente.uiState.value.esCliente)

        val conCliente = FichaUsuarioViewModel(repository, 8, 7)
        assertTrue(conCliente.uiState.value.esCliente)
        assertEquals("Marcela Fuentes", conCliente.uiState.value.nombre)
        conCliente.onTipoCambia(false)
        assertTrue(conCliente.uiState.value.esCliente)
        conCliente.onGuardar()
        assertTrue(conCliente.uiState.value.guardadoExitoso)
        assertEquals("Agroindustria", api.ultimaActualizacion?.giro)

        api.fallas["obtener"] = DatosPrueba.errorApi("No disponible")
        assertEquals("No disponible", FichaUsuarioViewModel(repository, 1, 7).uiState.value.errorGeneral)
    }

    @Test
    fun gestionUsuarios_listaFiltraYActivaCuentas() {
        val viewModel = GestionUsuariosViewModel(SesionFalsa(7, "JEFE_TECNICO"), repository, FotosFalsas())
        val estado = viewModel.uiState.value
        assertEquals(3, estado.personal.size)
        assertEquals("Ana Torres", estado.personal.first().nombre)
        assertEquals("Pendiente: asignar perfil", estado.personal.first().detalle)
        assertEquals("Marcela Fuentes", estado.clientes.single().nombre)
        assertEquals("Envasadora del Pacífico S.A. · Jefa de Mantenimiento", estado.clientes.single().detalle)
        assertEquals(4, estado.activos)
        assertTrue(estado.personal.first { it.id == 7L }.esUsuarioActual)

        viewModel.onPestanaCambia(PestanaUsuarios.CLIENTES)
        viewModel.onBusquedaCambia("marcela")
        viewModel.onFiltroRolCambia(FiltroRolUsuario.PENDIENTES)
        assertEquals(1, viewModel.uiState.value.usuariosVisibles.size)

        viewModel.onCambiarActivo(viewModel.uiState.value.personal.first { it.id == 7L })
        assertNull(api.ultimoCambioActivo)
        viewModel.onCambiarActivo(viewModel.uiState.value.personal.first { it.id == 1L })
        assertEquals(1L to false, api.ultimoCambioActivo)
        assertEquals("Matías quedó inactivo", viewModel.uiState.value.mensaje)

        viewModel.onMensajeMostrado()
        assertNull(viewModel.uiState.value.mensaje)
        viewModel.onUsuarioGuardado(esNuevo = true)
        assertTrue(viewModel.uiState.value.mensaje!!.startsWith("Usuario agregado"))
        viewModel.onUsuarioGuardado(esNuevo = false)
        assertEquals("Usuario actualizado", viewModel.uiState.value.mensaje)
    }

    @Test
    fun gestionUsuarios_erroresDelServidor() {
        api.fallas["cambiarActivo"] = DatosPrueba.errorApi("Sin permiso", 403)
        val viewModel = GestionUsuariosViewModel(SesionFalsa(7, "JEFE_TECNICO"), repository, FotosFalsas())
        viewModel.onCambiarActivo(viewModel.uiState.value.personal.first { it.id == 1L })
        assertEquals("Sin permiso", viewModel.uiState.value.mensaje)

        api.fallas["listar"] = DatosPrueba.errorApi("Servicio caído")
        viewModel.cargarUsuarios()
        assertEquals("Servicio caído", viewModel.uiState.value.mensaje)
    }

    @Test
    fun perfil_muestraDatosYManejaFotoYSesion() {
        val sesion = SesionFalsa(1, "TECNICO")
        val fotos = FotosFalsas(ruta = "perfil_1.jpg")
        val viewModel = PerfilViewModel(sesion, repository, fotos)
        assertEquals("Matías Godoy Herrera", viewModel.uiState.value.nombre)
        assertEquals("Perfil", viewModel.uiState.value.datos[2].etiqueta)
        assertFalse(viewModel.uiState.value.esJefeTecnico)

        viewModel.onPerfilActualizado()
        assertEquals(R.string.mensaje_perfil_actualizado, viewModel.uiState.value.mensaje)
        viewModel.onFotoCapturada(null)
        viewModel.onFotoElegida(null)
        viewModel.onUsarFoto()
        viewModel.onCancelarFoto()
        assertNull(viewModel.uiState.value.fotoPendiente)
        viewModel.onEliminarFoto()
        assertEquals(listOf<String?>("perfil_1.jpg"), fotos.eliminadas)
        assertEquals(R.string.mensaje_foto_eliminada, viewModel.uiState.value.mensaje)
        viewModel.onPermisoCamaraDenegado()
        assertEquals(R.string.mensaje_permiso_camara, viewModel.uiState.value.mensaje)
        viewModel.onMensajeMostrado()
        assertNull(viewModel.uiState.value.mensaje)
        viewModel.onCerrarSesion()
        assertTrue(viewModel.uiState.value.sesionCerrada)
        assertTrue(sesion.cerrada)
    }

    @Test
    fun perfil_deClienteYConError() {
        val viewModel = PerfilViewModel(SesionFalsa(8, "CLIENTE"), repository, FotosFalsas())
        assertTrue(viewModel.uiState.value.esCliente)
        assertEquals("Marcela Fuentes", viewModel.uiState.value.nombre)
        assertEquals("Empresa cliente", viewModel.uiState.value.datos[2].etiqueta)

        api.fallas["obtener"] = DatosPrueba.errorApi("Sin conexión")
        val conError = PerfilViewModel(SesionFalsa(1, "TECNICO"), repository, FotosFalsas())
        assertEquals("Sin conexión", conError.uiState.value.error)
    }
}
