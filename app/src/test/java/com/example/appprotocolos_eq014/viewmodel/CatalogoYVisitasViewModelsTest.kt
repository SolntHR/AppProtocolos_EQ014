package com.example.appprotocolos_eq014.viewmodel

import com.example.appprotocolos_eq014.data.FakeUsuarioApi
import com.example.appprotocolos_eq014.model.entidades.Visita
import com.example.appprotocolos_eq014.model.uistate.FiltroVisita
import com.example.appprotocolos_eq014.model.uistate.OpcionCatalogo
import com.example.appprotocolos_eq014.repository.CatalogoRepository
import com.example.appprotocolos_eq014.repository.InstrumentoRepository
import com.example.appprotocolos_eq014.repository.ProtocoloRepository
import com.example.appprotocolos_eq014.repository.RegistroCatalogoRepository
import com.example.appprotocolos_eq014.repository.UsuarioRepository
import com.example.appprotocolos_eq014.repository.VisitaRepository
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import com.example.appprotocolos_eq014.soporte.InstalacionApiFalsa
import com.example.appprotocolos_eq014.soporte.InstrumentoApiFalsa
import com.example.appprotocolos_eq014.soporte.ProtocoloApiFalsa
import com.example.appprotocolos_eq014.soporte.ReglaCorrutinas
import com.example.appprotocolos_eq014.soporte.SesionFalsa
import com.example.appprotocolos_eq014.util.Formato
import com.example.appprotocolos_eq014.util.ValidacionesCatalogo
import com.example.appprotocolos_eq014.util.ValidacionesVisita
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CatalogoYVisitasViewModelsTest {

    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val protocoloApi = ProtocoloApiFalsa()
    private val instalacionApi = InstalacionApiFalsa()
    private val instrumentoApi = InstrumentoApiFalsa()
    private val usuarioApi = FakeUsuarioApi()
    private val catalogo = CatalogoRepository(instalacionApi)
    private val registro = RegistroCatalogoRepository(instalacionApi, usuarioApi, protocoloApi)
    private val visitas = VisitaRepository(protocoloApi)
    private val protocolos = ProtocoloRepository(protocoloApi, instalacionApi, instrumentoApi, usuarioApi)
    private val usuarios = UsuarioRepository(usuarioApi)

    @Test
    fun inicio_tecnicoVeSusVisitas() {
        usuarioApi.usuarios = listOf(DatosPrueba.usuarioResponse(id = 1, rolCodigo = "TECNICO"))
        val viewModel = InicioViewModel(SesionFalsa(1, "TECNICO"), catalogo, visitas, usuarios, protocolos, registro)

        viewModel.cargarDatosInicio()

        val estado = viewModel.uiState.value
        assertEquals("Matías", estado.primerNombre)
        assertEquals(1, estado.visitas.size)
        assertEquals(0, estado.protocolosPorFormalizar)
        assertFalse(estado.isLoading)
    }

    @Test
    fun inicio_jefeVePendientesYPorFormalizar() {
        usuarioApi.usuarios = listOf(
            DatosPrueba.usuarioResponse(id = 7, rolCodigo = "JEFE_TECNICO", nombre = "Ricardo Espinoza"),
            DatosPrueba.usuarioResponse(id = 3, rolCodigo = "SIN_ASIGNAR")
        )
        val viewModel = InicioViewModel(SesionFalsa(7, "JEFE_TECNICO"), catalogo, visitas, usuarios, protocolos, registro)

        viewModel.cargarDatosInicio()

        assertEquals(1, viewModel.uiState.value.usuariosPendientes)
        assertEquals(1, viewModel.uiState.value.protocolosPorFormalizar)
    }

    @Test
    fun inicio_clienteVeEquiposYActasOError() {
        usuarioApi.usuarios = listOf(
            DatosPrueba.usuarioResponse(id = 8, rolCodigo = "CLIENTE", nombre = "Envasadora").copy(contactoNombre = "Marcela Fuentes")
        )
        val viewModel = InicioViewModel(SesionFalsa(8, "CLIENTE"), catalogo, visitas, usuarios, protocolos, registro)

        viewModel.cargarDatosInicio()

        assertEquals("Marcela", viewModel.uiState.value.primerNombre)
        assertEquals("Envasadora", viewModel.uiState.value.empresa)
        assertEquals("Transformador Rhona · Planta Lampa", viewModel.uiState.value.equiposCliente.single().descripcion)
        assertEquals(1, viewModel.uiState.value.actasCliente.size)

        val otro = InicioViewModel(SesionFalsa(9, "OTRO"), catalogo, visitas, usuarios, protocolos, registro)
        otro.cargarDatosInicio()
        assertFalse(otro.uiState.value.isLoading)

        usuarioApi.fallas["obtener"] = DatosPrueba.errorApi("Sin conexión")
        viewModel.cargarDatosInicio()
        assertEquals("Sin conexión", viewModel.uiState.value.error)
    }

    @Test
    fun inicio_avisaCuandoFaltaLaPreguntaDeSeguridad() {
        usuarioApi.usuarios = listOf(DatosPrueba.usuarioResponse(id = 1, rolCodigo = "TECNICO"))
        val viewModel = InicioViewModel(SesionFalsa(1, "TECNICO"), catalogo, visitas, usuarios, protocolos, registro)

        viewModel.cargarDatosInicio()
        assertTrue(viewModel.uiState.value.faltaPreguntaSeguridad)

        usuarioApi.usuarios = listOf(
            DatosPrueba.usuarioResponse(id = 1, rolCodigo = "TECNICO").copy(preguntaSeguridad = "¿Cuál es tu comida favorita?")
        )
        viewModel.cargarDatosInicio()
        assertFalse(viewModel.uiState.value.faltaPreguntaSeguridad)
    }

    @Test
    fun inicio_clienteSinPreguntaTambienRecibeElAviso() {
        usuarioApi.usuarios = listOf(DatosPrueba.usuarioResponse(id = 8, rolCodigo = "CLIENTE", nombre = "Envasadora"))
        val viewModel = InicioViewModel(SesionFalsa(8, "CLIENTE"), catalogo, visitas, usuarios, protocolos, registro)

        viewModel.cargarDatosInicio()

        assertTrue(viewModel.uiState.value.faltaPreguntaSeguridad)
    }

    @Test
    fun equipos_listadoFiltrosYAcceso() {
        val viewModel = EquiposViewModel(SesionFalsa(8, "CLIENTE"), catalogo)
        viewModel.cargar()
        assertEquals(1, viewModel.estado.value.equipos.size)

        viewModel.buscar("tr")
        viewModel.filtrarTipo(1)
        viewModel.filtrarInstalacion(1)
        assertEquals(1, viewModel.estado.value.filtrados.size)
        viewModel.limpiarFiltros()
        assertEquals("", viewModel.estado.value.busqueda)

        val sinRol = EquiposViewModel(SesionFalsa(1, null), catalogo)
        sinRol.cargar()
        assertEquals("No tienes acceso a los equipos.", sinRol.estado.value.error)

        instalacionApi.fallas["listarInstalaciones"] = DatosPrueba.errorApi("Sin conexión")
        viewModel.cargar()
        assertEquals("Sin conexión", viewModel.estado.value.error)
    }

    @Test
    fun detalleEquipo_muestraHistorialSegunElRol() {
        protocoloApi.resumenes = listOf(
            DatosPrueba.protocoloResumen(id = "a", estado = "FORMALIZADO"),
            DatosPrueba.protocoloResumen(id = "b", estado = "BORRADOR")
        )
        val cliente = DetalleEquipoViewModel(SesionFalsa(8, "CLIENTE"), catalogo, protocolos, 1)
        assertEquals("TR-01", cliente.estado.value.equipo?.tag)
        assertEquals(1, cliente.estado.value.protocolos.size)

        val tecnico = DetalleEquipoViewModel(SesionFalsa(1, "TECNICO"), catalogo, protocolos, 1)
        assertEquals(2, tecnico.estado.value.protocolos.size)

        assertEquals("El equipo no está disponible para tu cuenta.", DetalleEquipoViewModel(SesionFalsa(1, "TECNICO"), catalogo, protocolos, 99).estado.value.error)
        assertEquals("No tienes acceso a este equipo.", DetalleEquipoViewModel(SesionFalsa(1, null), catalogo, protocolos, 1).estado.value.error)
        protocoloApi.fallas["historialEquipo"] = DatosPrueba.errorApi("Sin conexión")
        assertEquals("Sin conexión", DetalleEquipoViewModel(SesionFalsa(1, "TECNICO"), catalogo, protocolos, 1).estado.value.error)
    }

    @Test
    fun visitas_listadoPorRolYFiltros() {
        val viewModel = VisitasViewModel(SesionFalsa(1, "TECNICO"), visitas, registro)
        viewModel.cargar()
        assertEquals(1, viewModel.estado.value.visitas.size)
        viewModel.buscar("ot")
        viewModel.filtrar(FiltroVisita.PROGRAMADAS)
        assertEquals(FiltroVisita.PROGRAMADAS, viewModel.estado.value.filtro)

        val cliente = VisitasViewModel(SesionFalsa(8, "CLIENTE"), visitas, registro)
        cliente.cargar()
        assertEquals(1, cliente.estado.value.visitas.size)

        val sinRol = VisitasViewModel(SesionFalsa(1, null), visitas, registro)
        sinRol.cargar()
        assertTrue(sinRol.estado.value.visitas.isEmpty())

        protocoloApi.fallas["listarVisitas"] = DatosPrueba.errorApi("Sin conexión")
        viewModel.cargar()
        assertEquals("Sin conexión", viewModel.estado.value.error)
    }

    @Test
    fun detalleVisita_cargaEliminaYValidaAcceso() {
        protocoloApi.acta = DatosPrueba.acta(
            protocolos = listOf(DatosPrueba.protocoloDetalle(id = "a"), DatosPrueba.protocoloDetalle(id = "b", estado = "BORRADOR"))
        )
        val tecnico = DetalleVisitaViewModel(SesionFalsa(1, "TECNICO"), visitas, registro, catalogo, 6)
        tecnico.cargar()
        assertEquals(2, tecnico.estado.value.visita?.protocolos?.size)
        assertEquals(1, tecnico.estado.value.equipos.size)

        val cliente = DetalleVisitaViewModel(SesionFalsa(8, "CLIENTE"), visitas, registro, catalogo, 6)
        cliente.cargar()
        assertEquals(1, cliente.estado.value.visita?.protocolos?.size)

        val ajena = DetalleVisitaViewModel(SesionFalsa(1, "TECNICO"), visitas, registro, catalogo, 99)
        ajena.cargar()
        assertEquals("No tienes acceso a esta visita.", ajena.estado.value.error)

        tecnico.eliminar()
        assertTrue(tecnico.estado.value.eliminada)
        assertEquals(listOf(6L), protocoloApi.visitasEliminadas)

        protocoloApi.fallas["eliminarVisita"] = DatosPrueba.errorApi("Tiene protocolos")
        val otra = DetalleVisitaViewModel(SesionFalsa(1, "TECNICO"), visitas, registro, catalogo, 6)
        otra.eliminar()
        assertEquals("Tiene protocolos", otra.estado.value.errorAccion)
        protocoloApi.fallas["acta"] = DatosPrueba.errorApi("Sin conexión")
        otra.cargar()
        assertEquals("Sin conexión", otra.estado.value.error)
    }

    @Test
    fun formularioVisita_creaUnaVisitaNueva() {
        usuarioApi.usuarios = listOf(
            DatosPrueba.usuarioResponse(id = 5, rolCodigo = "INGENIERO", nombre = "Andrea Contreras"),
            DatosPrueba.usuarioResponse(id = 1, rolCodigo = "TECNICO", nombre = "Matías Godoy"),
            DatosPrueba.usuarioResponse(id = 2, rolCodigo = "TECNICO", nombre = "Javiera Tapia", activo = false)
        )
        val viewModel = FormularioVisitaViewModel(5, registro, usuarios, visitas)
        assertEquals(1, viewModel.uiState.value.ingenieros.size)
        assertEquals(2, viewModel.uiState.value.personal.size)
        assertEquals(5L, viewModel.uiState.value.ingeniero?.id)

        viewModel.onNumeroOt("ot-mal")
        viewModel.guardar()
        assertEquals("Usa el formato OT-2026-0001", viewModel.uiState.value.errores[ValidacionesVisita.CAMPO_OT])

        viewModel.onNumeroOt("ot-2026-1300")
        viewModel.onInstalacion(viewModel.uiState.value.instalaciones.first())
        viewModel.onFecha(Formato.hoyPantalla())
        viewModel.onTipoVisita(Visita.PRUEBAS_Y_MANTENIMIENTO)
        viewModel.onIngeniero(OpcionCatalogo(5, "Andrea"))
        viewModel.onBusquedaTecnicos("mat")
        viewModel.onParticipante(1)
        viewModel.onParticipante(5)
        viewModel.onParticipante(5)
        viewModel.guardar()

        assertEquals(20L, viewModel.uiState.value.visitaCreadaId)
        assertEquals("OT-2026-1300", protocoloApi.ultimaVisita?.numeroOt)
        assertEquals(listOf(1L), protocoloApi.ultimaVisita?.participantes)
    }

    @Test
    fun formularioVisita_editaUnaVisitaYMuestraErrores() {
        protocoloApi.visitas = listOf(DatosPrueba.visitaResponse(id = 6, fecha = DatosPrueba.fechaEnDias(3)))
        usuarioApi.usuarios = listOf(DatosPrueba.usuarioResponse(id = 5, rolCodigo = "INGENIERO"))
        protocoloApi.fallas["actualizarVisita"] = DatosPrueba.errorApi("OT repetida", 409, mapOf(ValidacionesVisita.CAMPO_OT to "Ya existe"))
        val viewModel = FormularioVisitaViewModel(5, registro, usuarios, visitas, idVisita = 6)
        assertTrue(viewModel.uiState.value.editando)
        assertTrue(viewModel.uiState.value.instalacionBloqueada)
        assertEquals(setOf(1L), viewModel.uiState.value.participantes)

        viewModel.guardar()
        assertEquals("OT repetida", viewModel.uiState.value.error)
        assertEquals("Ya existe", viewModel.uiState.value.errores[ValidacionesVisita.CAMPO_OT])

        protocoloApi.fallas.remove("actualizarVisita")
        viewModel.guardar()
        assertEquals(6L, viewModel.uiState.value.visitaCreadaId)

        usuarioApi.fallas["listar"] = DatosPrueba.errorApi("Sin conexión")
        assertEquals("Sin conexión", FormularioVisitaViewModel(5, registro, usuarios, visitas).uiState.value.error)
    }

    @Test
    fun formularioEquipo_registraUnTransformador() {
        val viewModel = FormularioEquipoViewModel(SesionFalsa(1, "TECNICO"), registro, 1)
        assertTrue(viewModel.uiState.value.instalacionFija)
        assertEquals(1L, viewModel.uiState.value.instalacion?.id)

        viewModel.guardar()
        assertEquals("Selecciona el tipo de equipo", viewModel.uiState.value.errores[ValidacionesCatalogo.CAMPO_TIPO])

        viewModel.onTipo(OpcionCatalogo(1, "Transformador"))
        viewModel.onTag("tr-09")
        viewModel.onMarca(" Rhona ")
        viewModel.onModelo("TR-1500")
        viewModel.onNumeroSerie("S-9")
        viewModel.onAnio("2015a")
        viewModel.onPotencia("1500")
        viewModel.onTensiones("12")
        viewModel.onCorriente("72")
        viewModel.onMaxContactos("")
        viewModel.onObservaciones("Nuevo")
        viewModel.guardar()

        assertEquals(30L, viewModel.uiState.value.equipoGuardadoId)
        assertEquals("TR-09", instalacionApi.ultimoEquipo?.tag)
        assertEquals("Rhona", instalacionApi.ultimoEquipo?.marca)
        assertEquals(2015, instalacionApi.ultimoEquipo?.anio)
    }

    @Test
    fun formularioEquipo_tagRepetidoPermisosYErrores() {
        val viewModel = FormularioEquipoViewModel(SesionFalsa(1, "TECNICO"), registro, SIN_INSTALACION)
        assertFalse(viewModel.uiState.value.instalacionFija)
        viewModel.onInstalacionCreada(1)
        viewModel.onInstalacion(OpcionCatalogo(1, "Planta Lampa"))
        viewModel.onTipo(OpcionCatalogo(2, "Interruptor"))
        viewModel.onTag("TR-01")
        viewModel.onMaxContactos("80")
        viewModel.guardar()
        assertEquals("Ya existe en esta instalación", viewModel.uiState.value.errores[ValidacionesCatalogo.CAMPO_TAG])
        assertNotNull(viewModel.uiState.value.equipoExistente)
        viewModel.usarEquipoExistente()
        assertEquals(1L, viewModel.uiState.value.equipoGuardadoId)

        instalacionApi.fallas["listarEquipos"] = DatosPrueba.errorApi("Sin conexión")
        viewModel.onTag("INT-02")
        viewModel.guardar()
        assertEquals("Sin conexión", viewModel.uiState.value.error)

        val cliente = FormularioEquipoViewModel(SesionFalsa(8, "CLIENTE"), registro, 1)
        cliente.guardar()
        assertEquals("Tu perfil no puede registrar equipos.", cliente.uiState.value.error)

        instalacionApi.fallas["tiposEquipo"] = DatosPrueba.errorApi("Caído")
        assertEquals("Caído", FormularioEquipoViewModel(SesionFalsa(1, "TECNICO"), registro, 1).uiState.value.error)
    }

    @Test
    fun formularioInstalacion_creaValidaYRechazaRepetidas() {
        usuarioApi.usuarios = listOf(DatosPrueba.usuarioResponse(id = 8, rolCodigo = "CLIENTE", nombre = "Envasadora"))
        val viewModel = FormularioInstalacionViewModel(SesionFalsa(1, "TECNICO"), registro)
        assertEquals(1, viewModel.uiState.value.clientes.size)

        viewModel.onNombre("PL")
        viewModel.guardar()
        assertEquals("El nombre es muy corto", viewModel.uiState.value.errores[ValidacionesCatalogo.CAMPO_NOMBRE])

        viewModel.onCliente(OpcionCatalogo(8, "Envasadora"))
        viewModel.onComuna(OpcionCatalogo(1, "Lampa"))
        viewModel.onNombre("Planta Lampa")
        viewModel.guardar()
        assertEquals("Este cliente ya tiene una instalación con ese nombre", viewModel.uiState.value.errores[ValidacionesCatalogo.CAMPO_NOMBRE])

        viewModel.onNombre("Planta Sur")
        viewModel.onUbicacion(" Ruta 5 ")
        viewModel.onObservacionesAcceso(" ")
        viewModel.guardar()
        assertEquals(40L, viewModel.uiState.value.instalacionGuardadaId)
        assertEquals("Ruta 5", instalacionApi.ultimaInstalacion?.ubicacion)
        assertNull(instalacionApi.ultimaInstalacion?.observacionesAcceso)

        instalacionApi.fallas["crearInstalacion"] = DatosPrueba.errorApi("Caído")
        viewModel.onNombre("Planta Norte")
        viewModel.guardar()
        assertEquals("Caído", viewModel.uiState.value.error)

        val cliente = FormularioInstalacionViewModel(SesionFalsa(8, "CLIENTE"), registro)
        cliente.guardar()
        assertEquals("Tu perfil no puede registrar instalaciones.", cliente.uiState.value.error)
        instalacionApi.fallas["comunas"] = DatosPrueba.errorApi("Sin comunas")
        assertEquals("Sin comunas", FormularioInstalacionViewModel(SesionFalsa(1, "TECNICO"), registro).uiState.value.error)
    }

    @Test
    fun instrumentos_registraCalibracionConValidaciones() {
        val viewModel = InstrumentosViewModel(InstrumentoRepository(instrumentoApi))
        val instrumento = viewModel.uiState.value.instrumentos.single()

        viewModel.onGuardarCalibracion()
        viewModel.onRegistrarCalibracion(instrumento)
        assertEquals(Formato.hoyPantalla(), viewModel.uiState.value.fechaCalibracion)
        viewModel.onFechaCalibracionCambia("99-99-2026")
        viewModel.onFechaVencimientoCambia("01-01-2020")
        viewModel.onGuardarCalibracion()
        assertEquals("Fecha inválida. Formato: dd-mm-aaaa", viewModel.uiState.value.errorFechaCalibracion)

        viewModel.onFechaCalibracionCambia(Formato.enUnAnioPantalla())
        viewModel.onGuardarCalibracion()
        assertEquals("La calibración no puede ser una fecha futura", viewModel.uiState.value.errorFechaCalibracion)
        viewModel.onFechaCalibracionCambia(Formato.hoyPantalla())
        viewModel.onGuardarCalibracion()
        assertEquals("Debe ser posterior a la fecha de calibración", viewModel.uiState.value.errorFechaVencimiento)

        viewModel.onFechaVencimientoCambia("xx")
        viewModel.onGuardarCalibracion()
        assertEquals("Fecha inválida. Formato: dd-mm-aaaa", viewModel.uiState.value.errorFechaVencimiento)

        viewModel.onFechaVencimientoCambia(Formato.enUnAnioPantalla())
        viewModel.onGuardarCalibracion()
        assertNull(viewModel.uiState.value.instrumentoEditando)
        assertEquals("Calibración registrada para Megóhmetro 5 kV", viewModel.uiState.value.mensaje)
        viewModel.onMensajeMostrado()
        assertNull(viewModel.uiState.value.mensaje)

        instrumentoApi.fallas["registrarCalibracion"] = DatosPrueba.errorApi("Caído")
        viewModel.onRegistrarCalibracion(instrumento)
        viewModel.onGuardarCalibracion()
        assertEquals("Caído", viewModel.uiState.value.mensaje)
        viewModel.onCerrarFormulario()
        assertNull(viewModel.uiState.value.instrumentoEditando)

        instrumentoApi.fallas["listar"] = DatosPrueba.errorApi("Sin conexión")
        assertEquals("Sin conexión", InstrumentosViewModel(InstrumentoRepository(instrumentoApi)).uiState.value.mensaje)
    }

    @Test
    fun historial_comparaLecturasDeAislacion() {
        protocoloApi.resumenes = listOf(
            DatosPrueba.protocoloResumen(id = "a", numero = "PT-3", estado = "FORMALIZADO").copy(lectura1Min = 500.0, lectura10Min = 1000.0),
            DatosPrueba.protocoloResumen(id = "b", numero = "PT-2", estado = "REGISTRADO_TERRENO").copy(lectura1Min = 1000.0, lectura10Min = null),
            DatosPrueba.protocoloResumen(id = "c", numero = "PT-1", estado = "ANULADO"),
            DatosPrueba.protocoloResumen(id = "d", numero = "PT-0", estado = "BORRADOR").copy(lectura1Min = null)
        )
        val tecnico = HistorialViewModel(SesionFalsa(1, "TECNICO"), protocolos, catalogo, 1)
        val estado = tecnico.uiState.value
        assertEquals("TR-01", estado.tag)
        assertEquals(3, estado.protocolos.size)
        assertEquals(2, estado.comparacion.size)
        assertTrue(estado.haySignificativa)
        assertEquals("Formalizado", estado.protocolos.first().estado)
        assertTrue(estado.protocolos.first().detalle!!.contains("IP 2"))

        val cliente = HistorialViewModel(SesionFalsa(8, "CLIENTE"), protocolos, catalogo, 1)
        assertEquals(2, cliente.uiState.value.protocolos.size)
        assertEquals("Pendiente de formalización", cliente.uiState.value.protocolos[1].estado)

        assertEquals("No tienes acceso a este equipo", HistorialViewModel(SesionFalsa(1, "TECNICO"), protocolos, catalogo, 99).uiState.value.error)
        protocoloApi.fallas["historialEquipo"] = DatosPrueba.errorApi("Caído")
        assertEquals("Caído", HistorialViewModel(SesionFalsa(1, "TECNICO"), protocolos, catalogo, 1).uiState.value.error)
    }
}
