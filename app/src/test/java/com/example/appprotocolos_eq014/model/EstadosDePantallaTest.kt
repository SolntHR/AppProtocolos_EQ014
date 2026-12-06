package com.example.appprotocolos_eq014.model

import com.example.appprotocolos_eq014.model.catalogos.EstadoProtocolo
import com.example.appprotocolos_eq014.model.catalogos.ResultadoPrueba
import com.example.appprotocolos_eq014.model.catalogos.Rol
import com.example.appprotocolos_eq014.model.reglas.Comparacion
import com.example.appprotocolos_eq014.model.reglas.EstadoFila
import com.example.appprotocolos_eq014.model.reglas.Evaluacion
import com.example.appprotocolos_eq014.model.reglas.ReglasProtocolo
import com.example.appprotocolos_eq014.model.reglas.TipoPrueba
import com.example.appprotocolos_eq014.model.uistate.DetalleProtocoloUiState
import com.example.appprotocolos_eq014.model.uistate.DetalleVisitaUiState
import com.example.appprotocolos_eq014.model.uistate.EquiposUiState
import com.example.appprotocolos_eq014.model.uistate.FichaUsuarioUiState
import com.example.appprotocolos_eq014.model.uistate.FilaPruebaUi
import com.example.appprotocolos_eq014.model.uistate.FiltroRolUsuario
import com.example.appprotocolos_eq014.model.uistate.FiltroVisita
import com.example.appprotocolos_eq014.model.uistate.FormularioEquipoUiState
import com.example.appprotocolos_eq014.model.uistate.FormularioProtocoloUiState
import com.example.appprotocolos_eq014.model.uistate.FormularioVisitaUiState
import com.example.appprotocolos_eq014.model.uistate.GestionUsuariosUiState
import com.example.appprotocolos_eq014.model.uistate.InstrumentosUiState
import com.example.appprotocolos_eq014.model.uistate.ListaProtocolosUiState
import com.example.appprotocolos_eq014.model.uistate.OpcionCatalogo
import com.example.appprotocolos_eq014.model.uistate.PestanaUsuarios
import com.example.appprotocolos_eq014.model.uistate.RolPersonal
import com.example.appprotocolos_eq014.model.uistate.SeccionPruebaUi
import com.example.appprotocolos_eq014.model.uistate.UsuarioFila
import com.example.appprotocolos_eq014.model.uistate.VisitasUiState
import com.example.appprotocolos_eq014.model.uistate.esProgramada
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import com.example.appprotocolos_eq014.util.Fechas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EstadosDePantallaTest {

    private fun fila(estado: EstadoFila, resultado: ResultadoPrueba? = null, comparaciones: List<Comparacion> = emptyList()) =
        FilaPruebaUi(elemento = "AT-BT", evaluacion = Evaluacion(estado = estado, resultado = resultado, comparaciones = comparaciones))

    @Test
    fun equipos_filtraPorTextoTipoEInstalacion() {
        val equipos = listOf(
            DatosPrueba.equipo(id = 1, tag = "TR-01"),
            DatosPrueba.equipo(id = 2, tag = "INT-02", instalacionId = 2).copy(tipoEquipoId = 2)
        )
        val estado = EquiposUiState(equipos = equipos)
        assertEquals(2, estado.filtrados.size)
        assertEquals(1, estado.copy(busqueda = "int").filtrados.size)
        assertEquals(1, estado.copy(tipoId = 1).filtrados.size)
        assertEquals(1, estado.copy(instalacionId = 2).filtrados.size)
        assertTrue(estado.copy(busqueda = "zzz").filtrados.isEmpty())
    }

    @Test
    fun formularioEquipo_pideCamposSegunElTipo() {
        val transformador = FormularioEquipoUiState(tipo = OpcionCatalogo(ReglasProtocolo.TIPO_TRANSFORMADOR, "Transformador"))
        assertTrue(transformador.pidePotencia)
        assertFalse(transformador.pideContactos)
        assertTrue(transformador.pideCorriente)
        val celda = FormularioEquipoUiState(tipo = OpcionCatalogo(ReglasProtocolo.TIPO_CELDA, "Celda"))
        assertTrue(celda.pideContactos)
        assertFalse(FormularioEquipoUiState().pideCorriente)
    }

    @Test
    fun formularioVisita_buscaTecnicosSinOcultarLosElegidos() {
        val estado = FormularioVisitaUiState(
            personal = listOf(OpcionCatalogo(1, "Matías Godoy"), OpcionCatalogo(2, "Javiera Tapia")),
            participantes = setOf(1L)
        )
        assertEquals(2, estado.personalVisible.size)
        assertEquals(2, estado.copy(busquedaTecnicos = "javi").personalVisible.size)
        assertEquals(1, estado.copy(participantes = emptySet(), busquedaTecnicos = "javi").personalVisible.size)
        assertFalse(estado.editando)
        assertTrue(estado.copy(idVisita = 3).editando)
    }

    @Test
    fun gestionUsuarios_filtraPorPestanaRolYTexto() {
        val personal = listOf(
            UsuarioFila(1, "Matías Godoy", "Técnico", true, false, rolCodigo = "TECNICO"),
            UsuarioFila(2, "Ana Torres", "Sin perfil", true, false, rolCodigo = "SIN_ASIGNAR")
        )
        val clientes = listOf(UsuarioFila(8, "Marcela Fuentes", "Envasadora", true, false, rolCodigo = "CLIENTE"))
        val estado = GestionUsuariosUiState(personal = personal, clientes = clientes)
        assertEquals(2, estado.usuariosVisibles.size)
        assertEquals(1, estado.copy(filtroRol = FiltroRolUsuario.PENDIENTES).usuariosVisibles.size)
        assertEquals(1, estado.copy(busqueda = "godoy").usuariosVisibles.size)
        assertEquals(1, estado.copy(pestana = PestanaUsuarios.CLIENTES).usuariosVisibles.size)
        assertEquals(1, estado.cantidadCon(FiltroRolUsuario.TECNICOS))
        assertEquals(2, estado.cantidadCon(FiltroRolUsuario.TODOS))
        assertTrue(personal[1].pendiente)
        assertFalse(personal[0].pendiente)
    }

    @Test
    fun instrumentos_cuentaLosQueRequierenAtencion() {
        val estado = InstrumentosUiState(
            instrumentos = listOf(
                DatosPrueba.instrumento(id = 1, venceEnDias = 200),
                DatosPrueba.instrumento(id = 2, venceEnDias = 10),
                DatosPrueba.instrumento(id = 3, venceEnDias = -1)
            )
        )
        assertEquals(2, estado.porVencerOVencidos)
    }

    @Test
    fun listaProtocolos_indicadoresYFiltros() {
        val protocolos = listOf(
            DatosPrueba.protocolo(id = "1", numero = "PT-1", estado = EstadoProtocolo.REGISTRADO_TERRENO),
            DatosPrueba.protocolo(id = "2", numero = "PT-2", estado = EstadoProtocolo.OBSERVADO, usuarioRegistraId = 2),
            DatosPrueba.protocolo(
                id = "3", numero = "PT-3", estado = EstadoProtocolo.BORRADOR,
                fechaHoraPrueba = "${DatosPrueba.fechaEnDias(-14)} 10:00"
            )
        )
        val estado = ListaProtocolosUiState(idUsuario = 1, protocolos = protocolos)
        assertEquals(2, estado.pendientesFormalizar)
        assertEquals(1, estado.atrasados)
        assertEquals(3, estado.filtrados.size)
        assertEquals(1, estado.copy(filtroEstado = EstadoProtocolo.OBSERVADO).filtrados.size)
        assertEquals(2, estado.copy(soloMios = true).filtrados.size)
        assertEquals(1, estado.copy(soloAtrasados = true).filtrados.size)
        assertEquals(1, estado.copy(busqueda = "pt-2").filtrados.size)
        assertEquals(3, estado.copy(busqueda = "lampa").filtrados.size)
    }

    @Test
    fun detalleProtocolo_permisosSegunRolYEstado() {
        val borrador = DatosPrueba.protocolo(estado = EstadoProtocolo.BORRADOR)
        val tecnico = DetalleProtocoloUiState(idUsuario = 1, rolUsuario = Rol.TECNICO, detalle = borrador)
        assertTrue(tecnico.puedeEditar)
        assertFalse(tecnico.puedeRevisar)
        assertFalse(tecnico.puedeAnular)
        assertFalse(tecnico.copy(idUsuario = 2).puedeEditar)
        assertFalse(DetalleProtocoloUiState().puedeEditar)
        assertFalse(DetalleProtocoloUiState().puedeAnular)

        val registrado = DatosPrueba.protocolo(estado = EstadoProtocolo.REGISTRADO_TERRENO)
        val ingeniero = DetalleProtocoloUiState(idUsuario = 5, rolUsuario = Rol.INGENIERO, detalle = registrado)
        assertTrue(ingeniero.puedeRevisar)
        assertTrue(ingeniero.puedeAnular)
        assertFalse(ingeniero.copy(detalle = registrado.copy(estado = EstadoProtocolo.FORMALIZADO)).puedeAnular)
    }

    @Test
    fun visitas_filtraPorEstadoYBusqueda() {
        val hoy = Fechas.hoy()
        val enCurso = DatosPrueba.visita(id = 1, fecha = hoy)
        val programada = DatosPrueba.visita(id = 2, fecha = DatosPrueba.fechaEnDias(5))
        val cerrada = DatosPrueba.visita(id = 3, fecha = DatosPrueba.fechaEnDias(-5), cerrada = true)
        val estado = VisitasUiState(visitas = listOf(enCurso, programada, cerrada), hoy = hoy)
        assertTrue(programada.esProgramada(hoy))
        assertFalse(enCurso.esProgramada(hoy))
        assertEquals(3, estado.filtradas.size)
        assertEquals(listOf(enCurso), estado.copy(filtro = FiltroVisita.EN_CURSO).filtradas)
        assertEquals(listOf(programada), estado.copy(filtro = FiltroVisita.PROGRAMADAS).filtradas)
        assertEquals(listOf(cerrada), estado.copy(filtro = FiltroVisita.CERRADAS).filtradas)
        assertEquals(3, estado.copy(busqueda = "ot-2026").filtradas.size)
        assertTrue(estado.copy(busqueda = "nada").filtradas.isEmpty())
    }

    @Test
    fun detalleVisita_permisosDeEdicionEliminacionYCierre() {
        val hoy = Fechas.hoy()
        val programada = DatosPrueba.visita(fecha = DatosPrueba.fechaEnDias(3))
        val jefe = DetalleVisitaUiState(visita = programada, rol = Rol.JEFE_TECNICO, hoy = hoy)
        assertTrue(jefe.puedeEditarVisita)
        assertTrue(jefe.puedeEliminarVisita)
        assertTrue(jefe.puedeRegistrar)
        assertFalse(jefe.puedeCerrar)

        val registrada = DatosPrueba.visita(protocolos = listOf(DatosPrueba.protocolo(estado = EstadoProtocolo.REGISTRADO_TERRENO)))
        val tecnico = DetalleVisitaUiState(visita = registrada, rol = Rol.TECNICO, hoy = hoy)
        assertTrue(tecnico.puedeCerrar)
        assertFalse(tecnico.puedeEliminarVisita)
        val conBorrador = registrada.copy(protocolos = listOf(DatosPrueba.protocolo(estado = EstadoProtocolo.BORRADOR)))
        assertFalse(tecnico.copy(visita = conBorrador).puedeCerrar)
        assertFalse(DetalleVisitaUiState().puedeCerrar)
    }

    @Test
    fun fichaUsuario_cambioDeRolSegunElCaso() {
        assertTrue(FichaUsuarioUiState().puedeEditarRol)
        assertFalse(FichaUsuarioUiState().cambiaRol)
        val existente = FichaUsuarioUiState(esNuevo = false, rolPersonal = RolPersonal.INGENIERO, rolOriginal = RolPersonal.TECNICO)
        assertTrue(existente.cambiaRol)
        assertFalse(existente.copy(rolPersonal = RolPersonal.TECNICO).cambiaRol)
        assertFalse(existente.copy(esMiCuenta = true).puedeEditarRol)
        assertTrue(existente.copy(esCliente = true, pendiente = true).cambiaRol)
    }

    @Test
    fun seccionPrueba_resumeElEstadoDeSusFilas() {
        val seccion = SeccionPruebaUi(
            tipo = TipoPrueba.AISLACION,
            filas = listOf(
                fila(EstadoFila.COMPLETA, ResultadoPrueba.APROBADO),
                fila(EstadoFila.COMPLETA, ResultadoPrueba.OBSERVADO),
                fila(EstadoFila.INCOMPLETA)
            )
        )
        assertEquals(2, seccion.filasCompletas.size)
        assertTrue(seccion.filasConProblema)
        assertFalse(seccion.todasLasFilasCompletas)
        assertEquals(ResultadoPrueba.OBSERVADO, seccion.resultado)
        val noRealizada = seccion.copy(noRealizada = true)
        assertTrue(noRealizada.faltaMotivo)
        assertTrue(noRealizada.filasCompletas.isEmpty())
        assertFalse(noRealizada.filasConProblema)
        assertTrue(noRealizada.todasLasFilasCompletas)
        assertFalse(noRealizada.copy(motivoNoRealizada = "Energizado").faltaMotivo)
    }

    @Test
    fun formularioProtocolo_pasosResultadoYFotos() {
        val significativa = Comparacion("LECTURA_1MIN", "Lectura", 1000.0, 500.0, "MΩ", "PT-1")
        val secciones = listOf(
            SeccionPruebaUi(TipoPrueba.AISLACION, listOf(fila(EstadoFila.COMPLETA, ResultadoPrueba.APROBADO, listOf(significativa)))),
            SeccionPruebaUi(TipoPrueba.TTR, listOf(fila(EstadoFila.COMPLETA, ResultadoPrueba.RECHAZADO)))
        )
        val estado = FormularioProtocoloUiState(secciones = secciones, fotosNuevas = listOf(ByteArray(1)))
        assertEquals(ResultadoPrueba.RECHAZADO, estado.resultadoGlobal)
        assertTrue(estado.hayVariacionSignificativa)
        assertEquals(6, estado.pasos.size)
        assertEquals(4, estado.pasoObservaciones)
        assertEquals(5, estado.pasoResumen)
        assertFalse(estado.esUltimoPaso)
        assertTrue(estado.copy(paso = 5).esUltimoPaso)
        assertEquals(TipoPrueba.TTR, estado.seccionDelPaso(3)?.tipo)
        assertNull(estado.seccionDelPaso(0))
        assertEquals(1, estado.totalFotos)
        assertFalse(estado.esEdicion)
        assertTrue(estado.copy(idProtocolo = "p-1").esEdicion)
    }
}
