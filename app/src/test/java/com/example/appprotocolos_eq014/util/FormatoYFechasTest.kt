package com.example.appprotocolos_eq014.util

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatoYFechasTest {

    @Test
    fun numero_usaSeparadoresChilenos() {
        assertEquals("1.500", Formato.numero(1500.0))
        assertEquals("1.500,25", Formato.numero(1500.25, 2))
        assertEquals("12", Formato.numeroAutomatico(12.0))
        assertEquals("12,50", Formato.numeroAutomatico(12.5))
    }

    @Test
    fun fecha_convierteFormatoDeBaseDeDatosAPantalla() {
        assertEquals("24-11-2026", Formato.fecha("2026-11-24"))
        assertEquals("24-11-2026 10:30", Formato.fechaHora("2026-11-24 10:30:15"))
        assertEquals("sin fecha", Formato.fecha("sin fecha"))
    }

    @Test
    fun fechaParaGuardar_aceptaSoloFechasReales() {
        assertEquals("2026-11-24", Formato.fechaParaGuardar(" 24-11-2026 "))
        assertNull(Formato.fechaParaGuardar("31-02-2026"))
        assertNull(Formato.fechaParaGuardar("hoy"))
    }

    @Test
    fun diasHasta_cuentaDesdeHoy() {
        assertEquals(0L, Formato.diasHasta(LocalDate.now().toString()))
        assertEquals(10L, Formato.diasHasta(LocalDate.now().plusDays(10).toString()))
        assertNull(Formato.diasHasta("no es fecha"))
    }

    @Test
    fun fechasDePantalla_tienenElFormatoEsperado() {
        val hoy = Formato.hoyPantalla()
        assertEquals(LocalDate.now().toString(), Formato.fechaParaGuardar(hoy))
        assertEquals(LocalDate.now().plusYears(1).toString(), Formato.fechaParaGuardar(Formato.enUnAnioPantalla()))
        assertTrue(Formato.ahoraParaMostrar().startsWith(hoy))
        assertTrue(Formato.encabezadoHoy().isNotBlank())
    }

    @Test
    fun fechas_formateaFechasIsoConYSinHora() {
        assertEquals("01-12-2026", Fechas.fecha("2026-12-01"))
        assertEquals("01-12-2026", Fechas.fecha("2026-12-01 10:00"))
        assertEquals("01-12-2026 10:00", Fechas.fechaHora("2026-12-01 10:00:59"))
        assertEquals("-", Fechas.fecha(null))
        assertEquals("-", Fechas.fechaHora(" "))
        assertEquals("ayer", Fechas.fecha("ayer"))
        assertEquals("ayer", Fechas.fechaHora("ayer"))
        assertEquals(LocalDate.now().toString(), Fechas.hoy())
        assertNotNull(Fechas.ahora())
    }

    @Test
    fun diasHabilesDesde_noCuentaFinesDeSemana() {
        assertEquals(0, Fechas.diasHabilesDesde(Fechas.hoy()))
        assertEquals(0, Fechas.diasHabilesDesde("texto"))
        val haceDosSemanas = LocalDateTime.now().minusDays(14).toLocalDate().toString()
        assertEquals(10, Fechas.diasHabilesDesde(haceDosSemanas))
    }

    @Test
    fun formatoCl_quitaCerosDecimales() {
        assertEquals("2,5", 2.50.formatoCl(2))
        assertEquals("3", 3.0.formatoCl(1))
        assertEquals("1.234,57", 1234.567.formatoCl(2))
    }
}
