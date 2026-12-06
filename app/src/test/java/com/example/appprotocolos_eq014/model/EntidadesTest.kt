package com.example.appprotocolos_eq014.model

import com.example.appprotocolos_eq014.model.catalogos.EstadoProtocolo
import com.example.appprotocolos_eq014.model.catalogos.ResultadoPrueba
import com.example.appprotocolos_eq014.model.catalogos.Rol
import com.example.appprotocolos_eq014.model.entidades.Equipo
import com.example.appprotocolos_eq014.model.entidades.EstadoCalibracion
import com.example.appprotocolos_eq014.model.entidades.HistorialEstado
import com.example.appprotocolos_eq014.model.entidades.Prueba
import com.example.appprotocolos_eq014.model.entidades.Visita
import com.example.appprotocolos_eq014.model.registro.ErroresRegistro
import com.example.appprotocolos_eq014.model.reglas.Comparacion
import com.example.appprotocolos_eq014.model.reglas.Parametros
import com.example.appprotocolos_eq014.model.reglas.TipoPrueba
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EntidadesTest {

    @Test
    fun estadoProtocolo_etiquetasYVisibilidadParaElCliente() {
        assertEquals(EstadoProtocolo.FORMALIZADO, EstadoProtocolo.desdeId(4))
        assertEquals(EstadoProtocolo.BORRADOR, EstadoProtocolo.desdeId(99))
        assertEquals("Formalizado", EstadoProtocolo.FORMALIZADO.etiquetaCliente)
        assertEquals("Pendiente de formalización", EstadoProtocolo.OBSERVADO.etiquetaCliente)
        assertFalse(EstadoProtocolo.BORRADOR.visibleParaCliente)
        assertFalse(EstadoProtocolo.ANULADO.visibleParaCliente)
        assertTrue(EstadoProtocolo.REGISTRADO_TERRENO.visibleParaCliente)
        assertEquals(ResultadoPrueba.OBSERVADO, ResultadoPrueba.desdeId(2))
        assertNull(ResultadoPrueba.desdeId(null))
    }

    @Test
    fun rol_definePermisosPorPerfil() {
        assertTrue(Rol.puedeCrearProtocolos(Rol.TECNICO))
        assertFalse(Rol.puedeCrearProtocolos(Rol.CLIENTE))
        assertTrue(Rol.puedeFormalizar(Rol.INGENIERO))
        assertFalse(Rol.puedeFormalizar(Rol.TECNICO))
        assertTrue(Rol.puedeAsignarVisitas(Rol.JEFE_TECNICO))
        assertFalse(Rol.puedeAsignarVisitas(Rol.TECNICO))
        assertTrue(Rol.esPersonalInduztek(Rol.TECNICO))
        assertFalse(Rol.esPersonalInduztek(Rol.CLIENTE))
        assertFalse(Rol.esPersonalInduztek(""))
    }

    @Test
    fun equipo_describeTipoMarcaYSerie() {
        assertEquals("Transformador · Rhona · Serie S-1", DatosPrueba.equipo().descripcion)
        assertEquals("", Equipo(tag = "X").descripcion)
    }

    @Test
    fun instrumento_vigenciaYDescripcion() {
        val vigente = DatosPrueba.instrumento(venceEnDias = 200)
        assertEquals(EstadoCalibracion.VIGENTE, vigente.estadoCalibracion)
        assertEquals("Megger MIT525", vigente.descripcion)
        assertTrue(vigente.vigenteEn(DatosPrueba.fechaEnDias(0)))
        assertFalse(vigente.vigenteEn(DatosPrueba.fechaEnDias(300)))
        val sinMarca = vigente.copy(marca = "", modelo = "")
        assertEquals("Megóhmetro 5 kV", sinMarca.descripcion)
        assertFalse(DatosPrueba.instrumento(venceEnDias = null).vigenteEn(DatosPrueba.fechaEnDias(0)))
    }

    @Test
    fun protocolo_atrasoVariacionYMotivoDeObservacion() {
        val antiguo = DatosPrueba.protocolo(estado = EstadoProtocolo.BORRADOR, fechaHoraPrueba = "${DatosPrueba.fechaEnDias(-14)} 10:00")
        assertTrue(antiguo.atrasado)
        assertFalse(antiguo.copy(estado = EstadoProtocolo.FORMALIZADO).atrasado)
        assertFalse(DatosPrueba.protocolo().atrasado)
        assertFalse(DatosPrueba.protocolo().esNuevo)
        assertTrue(DatosPrueba.protocolo(id = "").esNuevo)

        val comparacion = Comparacion("LECTURA_1MIN", "Lectura", 1000.0, 500.0, "MΩ", "PT-1")
        val prueba = Prueba(tipo = TipoPrueba.AISLACION, elemento = "AT-BT", comparaciones = listOf(comparacion))
        assertTrue(DatosPrueba.protocolo().copy(pruebas = listOf(prueba)).tieneVariacionSignificativa)

        val historial = listOf(
            HistorialEstado(EstadoProtocolo.REGISTRADO_TERRENO, EstadoProtocolo.OBSERVADO, "Andrea", "2026-12-01 11:00", "Revisar TTR")
        )
        val observado = DatosPrueba.protocolo(estado = EstadoProtocolo.OBSERVADO).copy(historialEstados = historial)
        assertEquals("Revisar TTR", observado.motivoObservacion)
        assertNull(DatosPrueba.protocolo().copy(historialEstados = historial).motivoObservacion)
    }

    @Test
    fun prueba_convierteValoresEnMediciones() {
        val mediciones = Prueba.medicionesDesde(mapOf(Parametros.L1.codigo to 1500.0, Parametros.IP.codigo to 2.4, "OTRO" to 1.0))
        assertEquals(2, mediciones.size)
        assertEquals(1L, mediciones.first { it.parametroCodigo == Parametros.L1.codigo }.parametroId)
        assertEquals(0L, mediciones.first { it.parametroCodigo == Parametros.IP.codigo }.parametroId)
        val prueba = Prueba(tipo = TipoPrueba.AISLACION, elemento = "AT-BT", mediciones = mediciones)
        assertEquals(1500.0, prueba.valores.getValue(Parametros.L1.codigo), 0.0)
    }

    @Test
    fun visita_estadoYTipo() {
        val visita = DatosPrueba.visita(tipoVisita = Visita.PRUEBAS_Y_MANTENIMIENTO, cerrada = true)
        assertTrue(visita.cerrada)
        assertTrue(visita.incluyeMantenimiento)
        assertEquals("Pruebas y mantenimiento", visita.tipoVisitaTexto)
        assertEquals("Solo pruebas", DatosPrueba.visita().tipoVisitaTexto)
        assertFalse(DatosPrueba.visita().cerrada)
    }

    @Test
    fun comparacion_sinValorAnteriorNoEsSignificativa() {
        val comparacion = Comparacion("X", "X", 0.0, 10.0, "-", null)
        assertEquals(0.0, comparacion.variacionPct, 0.0)
        assertFalse(comparacion.significativa)
    }

    @Test
    fun erroresRegistro_detectaSiHayAlguno() {
        assertFalse(ErroresRegistro().hayErrores)
        assertTrue(ErroresRegistro(telefono = "x").hayErrores)
    }
}
