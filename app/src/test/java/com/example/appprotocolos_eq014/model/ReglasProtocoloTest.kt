package com.example.appprotocolos_eq014.model

import com.example.appprotocolos_eq014.model.catalogos.ResultadoPrueba
import com.example.appprotocolos_eq014.model.reglas.EstadoFila
import com.example.appprotocolos_eq014.model.reglas.MedicionAnterior
import com.example.appprotocolos_eq014.model.reglas.Parametros
import com.example.appprotocolos_eq014.model.reglas.ReglasProtocolo
import com.example.appprotocolos_eq014.model.reglas.TipoPrueba
import com.example.appprotocolos_eq014.model.reglas.peorResultado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasProtocoloTest {

    private val transformador = ReglasProtocolo.TIPO_TRANSFORMADOR
    private val interruptor = ReglasProtocolo.TIPO_INTERRUPTOR
    private val cable = ReglasProtocolo.TIPO_CABLE
    private val celda = ReglasProtocolo.TIPO_CELDA
    private val kv5 = mapOf(Parametros.KV.codigo to "5")

    private fun aislacion(
        valores: Map<String, String>,
        tipoEquipo: Long = transformador,
        comunes: Map<String, String> = kv5,
        unidad: String = "MΩ",
        anterior: MedicionAnterior? = null
    ) = ReglasProtocolo.evaluar(TipoPrueba.AISLACION, tipoEquipo, valores, comunes, unidad, true, null, anterior)

    @Test
    fun pruebasYElementos_dependenDelTipoDeEquipo() {
        assertEquals(listOf(TipoPrueba.AISLACION, TipoPrueba.TTR, TipoPrueba.DEVANADOS), ReglasProtocolo.pruebasPara(transformador))
        assertEquals(listOf(TipoPrueba.AISLACION, TipoPrueba.CONTACTOS), ReglasProtocolo.pruebasPara(interruptor))
        assertEquals(listOf(TipoPrueba.AISLACION, TipoPrueba.CONTACTOS), ReglasProtocolo.pruebasPara(celda))
        assertEquals(listOf(TipoPrueba.AISLACION), ReglasProtocolo.pruebasPara(cable))
        assertEquals(listOf(TipoPrueba.RELE), ReglasProtocolo.pruebasPara(ReglasProtocolo.TIPO_RELE))
        assertTrue(ReglasProtocolo.pruebasPara(99).isEmpty())
        assertEquals(listOf("AT-BT", "AT-T", "BT-T"), ReglasProtocolo.elementosPara(TipoPrueba.AISLACION, transformador))
        assertEquals(listOf("Fase R", "Fase S", "Fase T"), ReglasProtocolo.elementosPara(TipoPrueba.AISLACION, cable))
        assertEquals(listOf("Polo 1", "Polo 2", "Polo 3"), ReglasProtocolo.elementosPara(TipoPrueba.AISLACION, interruptor))
        assertEquals(3, ReglasProtocolo.elementosPara(TipoPrueba.TTR, transformador).size)
        assertEquals(6, ReglasProtocolo.elementosPara(TipoPrueba.DEVANADOS, transformador).size)
        assertEquals(3, ReglasProtocolo.elementosPara(TipoPrueba.CONTACTOS, interruptor).size)
        assertEquals(listOf("Función 50/51"), ReglasProtocolo.elementosPara(TipoPrueba.RELE, ReglasProtocolo.TIPO_RELE))
        assertEquals(2, ReglasProtocolo.camposFila(TipoPrueba.AISLACION, transformador).size)
        assertEquals(1, ReglasProtocolo.camposFila(TipoPrueba.AISLACION, interruptor).size)
        assertEquals("megóhmetro", ReglasProtocolo.palabraInstrumento(TipoPrueba.AISLACION))
        assertEquals("ttr", ReglasProtocolo.palabraInstrumento(TipoPrueba.TTR))
        assertEquals("micro-ohm", ReglasProtocolo.palabraInstrumento(TipoPrueba.DEVANADOS))
        assertEquals("micro-ohm", ReglasProtocolo.palabraInstrumento(TipoPrueba.CONTACTOS))
        assertEquals("inyección", ReglasProtocolo.palabraInstrumento(TipoPrueba.RELE))
    }

    @Test
    fun numeroYRelacionTeorica_interpretanTextoDelUsuario() {
        assertEquals(12.5, ReglasProtocolo.numero(" 12,5 ")!!, 0.0)
        assertEquals(1000.0, ReglasProtocolo.numero("1 000")!!, 0.0)
        assertNull(ReglasProtocolo.numero(""))
        assertNull(ReglasProtocolo.numero(null))
        assertNull(ReglasProtocolo.numero("abc"))
        assertNull(ReglasProtocolo.numero("NaN"))
        assertEquals(30.0, ReglasProtocolo.relacionTeorica("12/0,4 kV")!!, 0.0001)
        assertNull(ReglasProtocolo.relacionTeorica(null))
        assertNull(ReglasProtocolo.relacionTeorica("12"))
        assertNull(ReglasProtocolo.relacionTeorica("doce/0,4"))
        assertNull(ReglasProtocolo.relacionTeorica("12/x"))
        assertNull(ReglasProtocolo.relacionTeorica("12/0"))
    }

    @Test
    fun aislacion_calculaIndiceDePolarizacion() {
        val aprobada = aislacion(mapOf(Parametros.L1.codigo to "1500", Parametros.L10.codigo to "3600"))
        assertEquals(EstadoFila.COMPLETA, aprobada.estado)
        assertEquals(ResultadoPrueba.APROBADO, aprobada.resultado)
        assertEquals(2.4, aprobada.calculados.getValue(Parametros.IP.codigo), 0.0001)

        val observada = aislacion(mapOf(Parametros.L1.codigo to "1000", Parametros.L10.codigo to "1500"))
        assertEquals(ResultadoPrueba.OBSERVADO, observada.resultado)

        val ipBajo = aislacion(mapOf(Parametros.L1.codigo to "1000", Parametros.L10.codigo to "900"))
        assertEquals(ResultadoPrueba.RECHAZADO, ipBajo.resultado)

        val lecturaBaja = aislacion(mapOf(Parametros.L1.codigo to "50", Parametros.L10.codigo to "150"))
        assertEquals(ResultadoPrueba.RECHAZADO, lecturaBaja.resultado)
        assertTrue(lecturaBaja.detalle!!.contains("< 100"))

        val cero = aislacion(mapOf(Parametros.L1.codigo to "0", Parametros.L10.codigo to "10"))
        assertEquals(ResultadoPrueba.RECHAZADO, cero.resultado)
    }

    @Test
    fun aislacion_enGigaohmsSinLectura10YConErrores() {
        val giga = aislacion(mapOf(Parametros.L1.codigo to "2", Parametros.L10.codigo to "5"), unidad = "GΩ")
        assertEquals(2000.0, giga.calculados.getValue(Parametros.L1.codigo), 0.0)

        val polo = aislacion(mapOf(Parametros.L1.codigo to "500"), tipoEquipo = interruptor)
        assertEquals(ResultadoPrueba.APROBADO, polo.resultado)
        val poloBajo = aislacion(mapOf(Parametros.L1.codigo to "50"), tipoEquipo = interruptor)
        assertEquals(ResultadoPrueba.RECHAZADO, poloBajo.resultado)

        assertEquals(EstadoFila.VACIA, aislacion(emptyMap()).estado)
        val incompleta = aislacion(mapOf(Parametros.L1.codigo to "500"))
        assertEquals(EstadoFila.INCOMPLETA, incompleta.estado)
        assertTrue(incompleta.camposConError.contains(Parametros.L10.codigo))

        val texto = aislacion(mapOf(Parametros.L1.codigo to "abc", Parametros.L10.codigo to "1"))
        assertEquals(EstadoFila.INVALIDA, texto.estado)
        val negativa = aislacion(mapOf(Parametros.L1.codigo to "-1", Parametros.L10.codigo to "1"))
        assertEquals(EstadoFila.INVALIDA, negativa.estado)

        val sinKv = aislacion(mapOf(Parametros.L1.codigo to "500"), tipoEquipo = interruptor, comunes = emptyMap())
        assertEquals(EstadoFila.INCOMPLETA, sinKv.estado)
        val kvFuera = aislacion(mapOf(Parametros.L1.codigo to "500"), tipoEquipo = interruptor, comunes = mapOf(Parametros.KV.codigo to "20"))
        assertEquals(EstadoFila.INVALIDA, kvFuera.estado)
        val l1Fuera = aislacion(mapOf(Parametros.L1.codigo to "20000", Parametros.L10.codigo to "1"), unidad = "GΩ")
        assertEquals(EstadoFila.INVALIDA, l1Fuera.estado)
        val l10Fuera = aislacion(mapOf(Parametros.L1.codigo to "1", Parametros.L10.codigo to "20000"), unidad = "GΩ")
        assertEquals(EstadoFila.INVALIDA, l10Fuera.estado)
    }

    @Test
    fun aislacion_comparaConLaPruebaAnterior() {
        val anterior = MedicionAnterior("PT-2025-1", mapOf(Parametros.L1.codigo to 1000.0, Parametros.L10.codigo to 3000.0))

        val evaluacion = aislacion(mapOf(Parametros.L1.codigo to "500", Parametros.L10.codigo to "1500"), anterior = anterior)

        assertEquals(2, evaluacion.comparaciones.size)
        val l1 = evaluacion.comparaciones.first { it.codigo == Parametros.L1.codigo }
        assertEquals(-50.0, l1.variacionPct, 0.0001)
        assertTrue(l1.significativa)
        assertEquals("PT-2025-1", l1.numeroAnterior)
    }

    @Test
    fun ttr_calculaErrorDeRelacion() {
        fun ttr(teo: String, med: String, tap: String = "") = ReglasProtocolo.evaluar(
            TipoPrueba.TTR, transformador,
            mapOf(Parametros.REL_TEO.codigo to teo, Parametros.REL_MED.codigo to med),
            mapOf(Parametros.TAP.codigo to tap), "MΩ", true, null, null
        )
        assertEquals(ResultadoPrueba.APROBADO, ttr("30", "30.1").resultado)
        assertEquals(ResultadoPrueba.OBSERVADO, ttr("30", "30.25").resultado)
        assertEquals(ResultadoPrueba.RECHAZADO, ttr("30", "31").resultado)
        assertEquals(3.0, ttr("30", "30", "3").calculados.getValue(Parametros.TAP.codigo), 0.0)
        assertEquals(EstadoFila.INVALIDA, ttr("0", "30").estado)
        assertEquals(EstadoFila.INVALIDA, ttr("30", "0").estado)
        assertEquals(EstadoFila.INVALIDA, ttr("30", "30", "tres").estado)
    }

    @Test
    fun devanados_usaResultadoManual() {
        fun devanado(valor: String, manual: ResultadoPrueba?) = ReglasProtocolo.evaluar(
            TipoPrueba.DEVANADOS, transformador, mapOf(Parametros.R_FASE.codigo to valor), emptyMap(), "MΩ", true, manual, null
        )
        val pendiente = devanado("12", null)
        assertEquals(EstadoFila.COMPLETA, pendiente.estado)
        assertNull(pendiente.resultado)
        assertEquals(ResultadoPrueba.APROBADO, devanado("12", ResultadoPrueba.APROBADO).resultado)
        assertEquals(EstadoFila.INVALIDA, devanado("200000", null).estado)
    }

    @Test
    fun contactos_comparaContraElMaximoDePlaca() {
        fun contacto(valor: String, max: String?) = ReglasProtocolo.evaluar(
            TipoPrueba.CONTACTOS, interruptor, mapOf(Parametros.R_POLO.codigo to valor),
            max?.let { mapOf(Parametros.MAX_PLACA.codigo to it) }.orEmpty(), "MΩ", true, null, null
        )
        assertEquals(ResultadoPrueba.APROBADO, contacto("80", "100").resultado)
        assertEquals(ResultadoPrueba.OBSERVADO, contacto("110", "100").resultado)
        assertEquals(ResultadoPrueba.RECHAZADO, contacto("130", "100").resultado)
        assertEquals(EstadoFila.INCOMPLETA, contacto("80", null).estado)
        assertEquals(EstadoFila.INVALIDA, contacto("80", "0").estado)
        assertEquals(EstadoFila.INVALIDA, contacto("200000", "100").estado)
    }

    @Test
    fun rele_evaluaTiempoDeOperacion() {
        fun rele(medido: String?, opera: Boolean = true, ajuste: String = "5", esperado: String = "100") = ReglasProtocolo.evaluar(
            TipoPrueba.RELE, ReglasProtocolo.TIPO_RELE,
            buildMap {
                put(Parametros.I_AJUSTE.codigo, ajuste)
                put(Parametros.T_ESPERADO.codigo, esperado)
                put(Parametros.I_MEDIDA.codigo, "5.1")
                medido?.let { put(Parametros.T_MEDIDO.codigo, it) }
            },
            emptyMap(), "MΩ", opera, null, null
        )
        assertEquals(ResultadoPrueba.APROBADO, rele("103").resultado)
        assertEquals(ResultadoPrueba.OBSERVADO, rele("108").resultado)
        assertEquals(ResultadoPrueba.RECHAZADO, rele("150").resultado)
        val noOpera = rele(null, opera = false)
        assertEquals(ResultadoPrueba.RECHAZADO, noOpera.resultado)
        assertFalse(noOpera.calculados.containsKey(Parametros.T_MEDIDO.codigo))
        assertEquals(EstadoFila.INVALIDA, rele("100", ajuste = "0").estado)
        assertEquals(EstadoFila.INVALIDA, rele("100", esperado = "0").estado)
        assertEquals(EstadoFila.INVALIDA, rele("0").estado)
        assertEquals(EstadoFila.INCOMPLETA, rele(null).estado)
    }

    @Test
    fun resumenCalculo_describeCadaPrueba() {
        assertEquals("IP = 2,4", ReglasProtocolo.resumenCalculo(TipoPrueba.AISLACION, mapOf(Parametros.L1.codigo to 1500.0, Parametros.L10.codigo to 3600.0), null))
        assertNull(ReglasProtocolo.resumenCalculo(TipoPrueba.AISLACION, mapOf(Parametros.L1.codigo to 1500.0), null))
        assertEquals("Error = 1 %", ReglasProtocolo.resumenCalculo(TipoPrueba.TTR, mapOf(Parametros.REL_TEO.codigo to 30.0, Parametros.REL_MED.codigo to 30.3), null))
        assertNull(ReglasProtocolo.resumenCalculo(TipoPrueba.TTR, emptyMap(), null))
        assertNull(ReglasProtocolo.resumenCalculo(TipoPrueba.DEVANADOS, mapOf(Parametros.R_FASE.codigo to 1.0), null))
        assertEquals("80 % del máximo de placa", ReglasProtocolo.resumenCalculo(TipoPrueba.CONTACTOS, mapOf(Parametros.R_POLO.codigo to 80.0), 100.0))
        assertNull(ReglasProtocolo.resumenCalculo(TipoPrueba.CONTACTOS, mapOf(Parametros.R_POLO.codigo to 80.0), null))
        assertEquals("Diferencia = 5 %", ReglasProtocolo.resumenCalculo(TipoPrueba.RELE, mapOf(Parametros.T_ESPERADO.codigo to 100.0, Parametros.T_MEDIDO.codigo to 105.0), null))
        assertEquals("El relé no operó", ReglasProtocolo.resumenCalculo(TipoPrueba.RELE, mapOf(Parametros.T_ESPERADO.codigo to 100.0), null))
        assertNull(ReglasProtocolo.resumenCalculo(TipoPrueba.RELE, emptyMap(), null))
    }

    @Test
    fun comparar_ignoraValoresSinReferencia() {
        val anterior = MedicionAnterior("PT-1", mapOf(Parametros.REL_MED.codigo to 30.0))
        val comparaciones = ReglasProtocolo.comparar(TipoPrueba.TTR, mapOf(Parametros.REL_MED.codigo to 30.3), anterior)
        assertEquals(1, comparaciones.size)
        assertFalse(comparaciones.first().significativa)
        assertTrue(ReglasProtocolo.comparar(TipoPrueba.RELE, emptyMap(), anterior).isEmpty())
    }

    @Test
    fun parametrosYPeorResultado() {
        assertEquals(Parametros.L1, Parametros.porCodigo("LECTURA_1MIN"))
        assertEquals(Parametros.T_MEDIDO, Parametros.porId(12))
        assertNull(Parametros.porCodigo("X"))
        assertNull(Parametros.porId(99))
        assertEquals(17, Parametros.todos.size)
        assertEquals(TipoPrueba.RELE, TipoPrueba.desdeId(5))
        assertNull(TipoPrueba.desdeId(9))
        assertEquals(ResultadoPrueba.RECHAZADO, peorResultado(listOf(ResultadoPrueba.APROBADO, null, ResultadoPrueba.RECHAZADO)))
        assertNull(peorResultado(listOf(null)))
    }
}
