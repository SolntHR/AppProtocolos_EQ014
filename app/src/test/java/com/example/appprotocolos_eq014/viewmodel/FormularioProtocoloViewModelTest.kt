package com.example.appprotocolos_eq014.viewmodel

import com.example.appprotocolos_eq014.data.FakeUsuarioApi
import com.example.appprotocolos_eq014.model.catalogos.EstadoProtocolo
import com.example.appprotocolos_eq014.model.catalogos.ResultadoPrueba
import com.example.appprotocolos_eq014.model.entidades.Visita
import com.example.appprotocolos_eq014.model.reglas.EstadoFila
import com.example.appprotocolos_eq014.model.reglas.Parametros
import com.example.appprotocolos_eq014.model.reglas.TipoPrueba
import com.example.appprotocolos_eq014.repository.ProtocoloRepository
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import com.example.appprotocolos_eq014.soporte.InstalacionApiFalsa
import com.example.appprotocolos_eq014.soporte.InstrumentoApiFalsa
import com.example.appprotocolos_eq014.soporte.ProtocoloApiFalsa
import com.example.appprotocolos_eq014.soporte.ReglaCorrutinas
import com.example.appprotocolos_eq014.soporte.SesionFalsa
import com.example.appprotocolos_eq014.soporte.contextoVacio
import com.example.appprotocolos_eq014.util.ValidacionesProtocolo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FormularioProtocoloViewModelTest {

    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val protocoloApi = ProtocoloApiFalsa().apply { resumenes = emptyList() }
    private val instalacionApi = InstalacionApiFalsa()
    private val instrumentoApi = InstrumentoApiFalsa()
    private val usuarioApi = FakeUsuarioApi()
    private val repository = ProtocoloRepository(protocoloApi, instalacionApi, instrumentoApi, usuarioApi)
    private val notificados = mutableListOf<Pair<String, EstadoProtocolo>>()

    private fun viewModel(rol: String = "TECNICO", id: Long = 1) =
        FormularioProtocoloViewModel(SesionFalsa(id, rol), repository, contextoVacio()) { numero, estado -> notificados += numero to estado }

    private fun completarAislacion(vm: FormularioProtocoloViewModel) {
        repeat(3) { fila ->
            vm.onValorFila(TipoPrueba.AISLACION, fila, Parametros.L1.codigo, "1500")
            vm.onValorFila(TipoPrueba.AISLACION, fila, Parametros.L10.codigo, "3600")
        }
    }

    @Test
    fun nuevoProtocolo_preparaLasPruebasDelTransformador() {
        val vm = viewModel()
        vm.iniciar(6, null, 1)

        val estado = vm.uiState.value
        assertFalse(estado.cargando)
        assertEquals("Ricardo Espinoza Lagos", estado.tecnicoNombre)
        assertEquals(1L, estado.equipoSeleccionado?.id)
        assertEquals(listOf(TipoPrueba.AISLACION, TipoPrueba.TTR, TipoPrueba.DEVANADOS), estado.secciones.map { it.tipo })
        assertEquals("5", estado.secciones.first().comunes[Parametros.KV.codigo])
        assertEquals(1L, estado.secciones.first().instrumentoId)
        assertEquals(7, estado.pasos.size)

        vm.iniciar(6, null, 1)
        assertEquals(1, usuarioApi.llamadas.count { it == "obtener" })
    }

    @Test
    fun nuevoProtocolo_validaCondicionesYGuardaBorrador() {
        val vm = viewModel()
        vm.iniciar(6, null, 1)

        vm.onTemperaturaCambia("abc")
        assertEquals("Ingresa un número", vm.uiState.value.errorTemperatura)
        vm.onTemperaturaCambia("70")
        assertEquals("Rango permitido: -30 a 60 °C", vm.uiState.value.errorTemperatura)
        vm.onTemperaturaCambia("")
        assertNull(vm.uiState.value.errorTemperatura)
        vm.onTemperaturaCambia("20")
        vm.onHumedadCambia("x")
        assertEquals("Ingresa un número", vm.uiState.value.errorHumedad)
        vm.onHumedadCambia("120")
        assertEquals("Rango permitido: 0 a 100 %", vm.uiState.value.errorHumedad)
        vm.onHumedadCambia("")
        vm.onHumedadCambia("45")

        vm.onValorFila(TipoPrueba.AISLACION, 0, Parametros.L1.codigo, "1500")
        vm.onValorFila(TipoPrueba.AISLACION, 0, Parametros.L10.codigo, "3600")
        vm.onOperaFila(TipoPrueba.AISLACION, 0, true)
        vm.onComun(TipoPrueba.AISLACION, Parametros.KV.codigo, "5")
        vm.onUnidadAislacion(TipoPrueba.AISLACION, "MΩ")
        vm.onInstrumento(TipoPrueba.AISLACION, 1)
        vm.onComentarioSeccion(TipoPrueba.AISLACION, "Sin novedad")
        vm.onResultadoManual(TipoPrueba.DEVANADOS, 0, ResultadoPrueba.APROBADO)
        vm.onDescripcionMantenimiento("")
        vm.onObservaciones("Todo en orden")
        assertEquals(EstadoFila.COMPLETA, vm.uiState.value.secciones.first().filas.first().evaluacion.estado)
        assertNull(vm.uiState.value.secciones[2].filas.first().resultadoManual)

        vm.guardarBorrador()

        assertEquals("p-nuevo", vm.uiState.value.protocoloGuardadoId)
        assertEquals("Borrador guardado", vm.uiState.value.mensajeGuardado)
        assertEquals(false, protocoloApi.ultimoProtocolo?.registrar)
        assertEquals(1, protocoloApi.ultimoProtocolo?.pruebas?.size)
        assertEquals(EstadoProtocolo.BORRADOR, notificados.single().second)
        vm.onGuardadoConsumido()
        assertNull(vm.uiState.value.protocoloGuardadoId)
    }

    @Test
    fun nuevoProtocolo_registrarExigeTodoCompleto() {
        val vm = viewModel()
        vm.iniciar(6, null, 1)

        vm.registrarEnTerreno()
        assertTrue(vm.uiState.value.intentado)
        assertEquals(ValidacionesProtocolo.COMPLETA_ESTE_DATO, vm.uiState.value.errorTemperatura)
        assertNull(vm.uiState.value.protocoloGuardadoId)

        vm.onTemperaturaCambia("20")
        vm.onHumedadCambia("45")
        completarAislacion(vm)
        vm.onNoRealizada(TipoPrueba.TTR, true)
        vm.onMotivoNoRealizada(TipoPrueba.TTR, "Sin acceso al cambiador")
        vm.onNoRealizada(TipoPrueba.DEVANADOS, true)
        vm.onMotivoNoRealizada(TipoPrueba.DEVANADOS, "Equipo energizado")
        vm.registrarEnTerreno()

        assertEquals("Protocolo registrado en terreno", vm.uiState.value.mensajeGuardado)
        assertEquals(true, protocoloApi.ultimoProtocolo?.registrar)
        assertEquals(5, protocoloApi.ultimoProtocolo?.pruebas?.size)
        assertEquals(EstadoProtocolo.REGISTRADO_TERRENO, notificados.single().second)
    }

    @Test
    fun navegacionEntrePasosYBorradorConProblemas() {
        val vm = viewModel()
        vm.iniciar(null, null)
        vm.siguiente()
        assertEquals("Selecciona la visita", vm.uiState.value.errorVisita)
        assertEquals(0, vm.uiState.value.paso)

        vm.seleccionarVisita(vm.uiState.value.visitas.first())
        assertEquals(1, vm.uiState.value.equipos.size)
        vm.seleccionarEquipo(vm.uiState.value.equipos.first())
        vm.siguiente()
        assertEquals(1, vm.uiState.value.paso)
        vm.irAPaso(99)
        assertTrue(vm.uiState.value.esUltimoPaso)
        vm.anterior()
        assertEquals(vm.uiState.value.pasoObservaciones, vm.uiState.value.paso)

        vm.onTemperaturaCambia("70")
        vm.guardarBorrador()
        assertEquals(ValidacionesProtocolo.PASO_CONDICIONES, vm.uiState.value.paso)
        assertTrue(vm.uiState.value.error!!.startsWith("Falta completar"))
    }

    @Test
    fun equiposDeOtrosTipos_prellenanValoresDePlaca() {
        instalacionApi.equipos = listOf(
            DatosPrueba.equipoResponse(id = 2, tag = "INT-01", tipoEquipoId = 2).copy(maxContactosUohm = 80.0),
            DatosPrueba.equipoResponse(id = 5, tag = "REL-01", tipoEquipoId = 5).copy(corrienteA = 5.0),
            DatosPrueba.equipoResponse(id = 1, tag = "TR-01", tipoEquipoId = 1)
        )
        val vm = viewModel()
        vm.iniciar(6, null)
        val equipos = vm.uiState.value.equipos

        vm.seleccionarEquipo(equipos.first { it.id == 2L })
        assertEquals("80", vm.uiState.value.secciones[1].comunes[Parametros.MAX_PLACA.codigo])
        vm.seleccionarEquipo(equipos.first { it.id == 5L })
        assertEquals("5", vm.uiState.value.secciones.single().filas.single().valores[Parametros.I_AJUSTE.codigo])
        vm.seleccionarEquipo(equipos.first { it.id == 1L }.copy(tensiones = "12/0,4"))
        assertEquals("30", vm.uiState.value.secciones[1].filas.first().valores[Parametros.REL_TEO.codigo])

        vm.onEquipoCreado(2)
        assertEquals(2L, vm.uiState.value.equipoSeleccionado?.id)
    }

    @Test
    fun edicion_cargaElProtocoloGuardadoYActualiza() {
        protocoloApi.resumenes = listOf(DatosPrueba.protocoloResumen(id = "p-1", equipoId = 1))
        protocoloApi.detalles["p-1"] = DatosPrueba.protocoloDetalle(
            estado = "OBSERVADO",
            pruebas = listOf(
                DatosPrueba.pruebaResponse(),
                DatosPrueba.pruebaResponse(
                    id = 11, tipoPruebaId = 2, elemento = "Fase H1-X1", resultado = "APROBADO",
                    mediciones = listOf(
                        DatosPrueba.medicionResponse("RELACION_TEORICA", 4, 30.0),
                        DatosPrueba.medicionResponse("RELACION_MEDIDA", 5, 30.05),
                        DatosPrueba.medicionResponse("POSICION_TAP", 6, 3.0)
                    )
                ),
                DatosPrueba.pruebaResponse(id = 12, tipoPruebaId = 3, elemento = "Todos los elementos", realizada = false, resultado = null, mediciones = emptyList())
            )
        )
        val vm = viewModel()
        vm.iniciar(null, "p-1")

        val estado = vm.uiState.value
        assertTrue(estado.esEdicion)
        assertEquals(EstadoProtocolo.OBSERVADO, estado.estadoActual)
        assertEquals("Revisar TTR", estado.motivoObservacion)
        assertEquals("20", estado.temperatura)
        assertEquals(1, estado.fotosGuardadas.size)
        assertEquals("1500", estado.secciones[0].filas[0].valores[Parametros.L1.codigo])
        assertEquals("3", estado.secciones[1].comunes[Parametros.TAP.codigo])
        assertTrue(estado.secciones[2].noRealizada)
        assertEquals(EstadoFila.COMPLETA, estado.secciones[1].filas[0].evaluacion.estado)

        vm.seleccionarVisita(DatosPrueba.visita(id = 9))
        vm.seleccionarEquipo(DatosPrueba.equipo(id = 9))
        assertEquals(1L, vm.uiState.value.equipoSeleccionado?.id)

        vm.onEliminarFotoGuardada(3)
        assertTrue(vm.uiState.value.fotosGuardadas.isEmpty())
        protocoloApi.fallas["eliminarEvidencia"] = DatosPrueba.errorApi("No se pudo eliminar")
        vm.onEliminarFotoGuardada(4)
        assertEquals("No se pudo eliminar", vm.uiState.value.errorFotos)

        vm.guardarBorrador()
        assertEquals("p-1", vm.uiState.value.protocoloGuardadoId)
        assertTrue(protocoloApi.llamadas.contains("actualizarProtocolo"))
    }

    @Test
    fun edicion_soloLaPermiteQuienCreoElProtocolo() {
        protocoloApi.detalles["p-1"] = DatosPrueba.protocoloDetalle(usuarioRegistraId = 2)
        val vm = viewModel()
        vm.iniciar(null, "p-1")
        assertTrue(vm.uiState.value.error!!.contains("RN-17"))
    }

    @Test
    fun ingenieroIndicaResultadoManualDeDevanados() {
        val vm = viewModel(rol = "INGENIERO", id = 5)
        vm.iniciar(6, null, 1)
        vm.onValorFila(TipoPrueba.DEVANADOS, 0, Parametros.R_FASE.codigo, "12")
        vm.onResultadoManual(TipoPrueba.DEVANADOS, 0, ResultadoPrueba.OBSERVADO)
        assertEquals(ResultadoPrueba.OBSERVADO, vm.uiState.value.secciones[2].filas[0].evaluacion.resultado)
    }

    @Test
    fun fotosYErroresDelServidor() {
        val vm = viewModel()
        vm.iniciar(6, null, 1)
        vm.onFotoElegida(null)
        vm.onFotoCapturada(null)
        vm.onQuitarFotoNueva(0)
        vm.onPermisoCamaraDenegado()
        assertTrue(vm.uiState.value.errorFotos!!.startsWith("Sin permiso de cámara"))

        protocoloApi.fallas["crearProtocolo"] = DatosPrueba.errorApi("Datos incompletos", 400, mapOf("temperaturaC" to "Indica la temperatura"))
        vm.guardarBorrador()
        assertEquals("Indica la temperatura", vm.uiState.value.error)
        assertFalse(vm.uiState.value.guardando)

        protocoloApi.fallas["medicionesAnteriores"] = DatosPrueba.errorApi("Sin historial")
        vm.seleccionarEquipo(DatosPrueba.equipo())
        assertEquals("Sin historial", vm.uiState.value.error)

        instalacionApi.fallas["listarEquipos"] = DatosPrueba.errorApi("Sin equipos")
        vm.seleccionarVisita(DatosPrueba.visita(tipoVisita = Visita.PRUEBAS_Y_MANTENIMIENTO))
        assertEquals("Sin equipos", vm.uiState.value.error)

        usuarioApi.fallas["obtener"] = DatosPrueba.errorApi("Sin conexión")
        vm.descartar()
        vm.iniciar(6, null, 1)
        assertEquals("Sin conexión", vm.uiState.value.error)
        assertNotNull(vm.uiState.value.fechaHoraPrueba)
    }
}
