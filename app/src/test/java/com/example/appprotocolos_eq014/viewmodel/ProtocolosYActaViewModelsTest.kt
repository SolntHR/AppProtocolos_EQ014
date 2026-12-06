package com.example.appprotocolos_eq014.viewmodel

import com.example.appprotocolos_eq014.data.FakeUsuarioApi
import com.example.appprotocolos_eq014.model.catalogos.EstadoProtocolo
import com.example.appprotocolos_eq014.repository.ProtocoloRepository
import com.example.appprotocolos_eq014.repository.RegistroCatalogoRepository
import com.example.appprotocolos_eq014.repository.VisitaRepository
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import com.example.appprotocolos_eq014.soporte.InstalacionApiFalsa
import com.example.appprotocolos_eq014.soporte.InstrumentoApiFalsa
import com.example.appprotocolos_eq014.soporte.ProtocoloApiFalsa
import com.example.appprotocolos_eq014.soporte.ReglaCorrutinas
import com.example.appprotocolos_eq014.soporte.SesionFalsa
import com.example.appprotocolos_eq014.soporte.contextoVacio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProtocolosYActaViewModelsTest {

    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val protocoloApi = ProtocoloApiFalsa()
    private val instalacionApi = InstalacionApiFalsa()
    private val usuarioApi = FakeUsuarioApi()
    private val protocolos = ProtocoloRepository(protocoloApi, instalacionApi, InstrumentoApiFalsa(), usuarioApi)
    private val visitas = VisitaRepository(protocoloApi)
    private val registro = RegistroCatalogoRepository(instalacionApi, usuarioApi, protocoloApi)
    private val notificados = mutableListOf<Pair<String, Any>>()

    private fun protocolosViewModel(rol: String?, id: Long = 5) =
        ProtocolosViewModel(SesionFalsa(id, rol), protocolos, contextoVacio()) { numero, estado -> notificados += numero to estado }

    private fun actaViewModel(rol: String, id: Long = 1, idVisita: Long = 6) =
        ActaViewModel(SesionFalsa(id, rol), visitas, registro, contextoVacio(), idVisita) { ot, receptor -> notificados += ot to receptor }

    @Test
    fun lista_cargaIndicadoresYFiltros() {
        val viewModel = protocolosViewModel("INGENIERO")
        viewModel.cargarLista()
        assertEquals(1, viewModel.lista.value.protocolos.size)
        assertEquals(2.0, viewModel.lista.value.promedioDiasFormalizacion!!, 0.0)

        viewModel.onFiltroEstado(EstadoProtocolo.REGISTRADO_TERRENO)
        viewModel.onBusqueda("pt")
        viewModel.onSoloMios(true)
        viewModel.onSoloAtrasados(false)
        assertTrue(viewModel.lista.value.filtrados.isEmpty())

        val cliente = protocolosViewModel("CLIENTE")
        cliente.cargarLista()
        assertEquals("Sin permiso.", cliente.lista.value.error)

        protocoloApi.fallas["indicadores"] = DatosPrueba.errorApi("Caído")
        viewModel.cargarLista()
        assertEquals("Caído", viewModel.lista.value.error)
    }

    @Test
    fun detalle_formalizarExigeComentarioSiHayVariacionSignificativa() {
        protocoloApi.anteriores = listOf(DatosPrueba.medicionAnterior(codigo = "LECTURA_1MIN", valor = 1000.0))
        val viewModel = protocolosViewModel("INGENIERO")
        viewModel.cambiarEstado(EstadoProtocolo.FORMALIZADO, null)
        viewModel.cargarDetalle("p-1")
        assertTrue(viewModel.detalle.value.detalle!!.tieneVariacionSignificativa)
        assertEquals(1, viewModel.detalle.value.historialEquipo.size)

        viewModel.cambiarEstado(EstadoProtocolo.FORMALIZADO, " ")
        assertTrue(viewModel.detalle.value.error!!.contains("RN-09"))

        viewModel.cambiarEstado(EstadoProtocolo.FORMALIZADO, "Revisado en terreno")
        assertEquals("Protocolo formalizado", viewModel.detalle.value.mensaje)
        assertEquals("FORMALIZADO", protocoloApi.ultimoCambioEstado?.estado)
        assertEquals(listOf<Pair<String, Any>>("PT-2026-00000001" to EstadoProtocolo.FORMALIZADO), notificados)
        viewModel.onMensajeMostrado()
        assertNull(viewModel.detalle.value.mensaje)
    }

    @Test
    fun detalle_erroresYPermisos() {
        val viewModel = protocolosViewModel("INGENIERO")
        viewModel.cargarDetalle("p-1")
        protocoloApi.fallas["cambiarEstado"] = DatosPrueba.errorApi("No permitido", 400, mapOf("estado" to "Estado inválido"))
        viewModel.cambiarEstado(EstadoProtocolo.ANULADO, "Duplicado")
        assertEquals("Estado inválido", viewModel.detalle.value.error)
        assertFalse(viewModel.detalle.value.procesando)

        protocoloApi.fallas["obtenerProtocolo"] = DatosPrueba.errorApi("No existe")
        viewModel.cargarDetalle("p-9")
        assertEquals("No existe", viewModel.detalle.value.error)

        val cliente = protocolosViewModel("CLIENTE")
        cliente.cargarDetalle("p-1")
        assertEquals("Sin permiso.", cliente.detalle.value.error)
    }

    @Test
    fun acta_tecnicoCierraLaVisitaConRecepcion() {
        val viewModel = actaViewModel("TECNICO")
        assertTrue(viewModel.uiState.value.puedeRegistrarRecepcion)

        viewModel.onRegistrarRecepcion()
        assertEquals("Ingresa el nombre de quien recibe", viewModel.uiState.value.errorNombre)
        assertEquals("Ingresa el RUT", viewModel.uiState.value.errorRut)
        assertEquals("Ingresa el cargo", viewModel.uiState.value.errorCargo)

        viewModel.onNombreCambia(" Marcela Fuentes ")
        viewModel.onRutCambia("138719057")
        viewModel.onCargoCambia("Jefa de Mantenimiento")
        viewModel.onRegistrarRecepcion()

        assertTrue(viewModel.uiState.value.recienRegistrada)
        assertFalse(viewModel.uiState.value.puedeRegistrarRecepcion)
        assertEquals("13.871.905-7", protocoloApi.ultimaRecepcion?.receptorRut)
        assertEquals(listOf<Pair<String, Any>>("OT-2026-1215" to "Marcela Fuentes"), notificados)
    }

    @Test
    fun acta_noSeCierraConProtocolosPendientesOSinProtocolos() {
        protocoloApi.acta = DatosPrueba.acta(protocolos = listOf(DatosPrueba.protocoloDetalle(estado = "BORRADOR")))
        val conBorrador = actaViewModel("INGENIERO")
        conBorrador.onNombreCambia("Marcela")
        conBorrador.onRutCambia("13.871.905-7")
        conBorrador.onCargoCambia("Jefa")
        conBorrador.onRegistrarRecepcion()
        assertTrue(conBorrador.uiState.value.errorGeneral!!.startsWith("No se puede cerrar la visita. Faltan por registrar"))

        protocoloApi.acta = DatosPrueba.acta(protocolos = emptyList())
        val vacia = actaViewModel("TECNICO")
        vacia.onNombreCambia("Marcela")
        vacia.onRutCambia("13.871.905-7")
        vacia.onCargoCambia("Jefa")
        vacia.onRegistrarRecepcion()
        assertEquals("No se puede cerrar la visita: aún no tiene protocolos registrados.", vacia.uiState.value.errorGeneral)
    }

    @Test
    fun acta_errorDelServidorYAccesoDelCliente() {
        protocoloApi.fallas["registrarRecepcion"] = DatosPrueba.errorApi("Datos inválidos", 400, mapOf("receptorRut" to "RUT inválido"))
        val viewModel = actaViewModel("TECNICO")
        viewModel.onNombreCambia("Marcela")
        viewModel.onRutCambia("13.871.905-7")
        viewModel.onCargoCambia("Jefa")
        viewModel.onRegistrarRecepcion()
        assertEquals("RUT inválido", viewModel.uiState.value.errorRut)
        assertEquals("Datos inválidos", viewModel.uiState.value.errorGeneral)

        protocoloApi.acta = DatosPrueba.acta(
            protocolos = listOf(DatosPrueba.protocoloDetalle(id = "a"), DatosPrueba.protocoloDetalle(id = "b", estado = "BORRADOR"))
        )
        val cliente = actaViewModel("CLIENTE", id = 8)
        assertEquals(1, cliente.uiState.value.acta?.protocolos?.size)
        assertFalse(cliente.uiState.value.puedeRegistrarRecepcion)
        assertEquals("No tienes acceso a esta acta.", actaViewModel("CLIENTE", id = 8, idVisita = 99).uiState.value.errorGeneral)

        protocoloApi.fallas["acta"] = DatosPrueba.errorApi("Caído")
        assertEquals("Caído", actaViewModel("TECNICO").uiState.value.errorGeneral)
    }
}
