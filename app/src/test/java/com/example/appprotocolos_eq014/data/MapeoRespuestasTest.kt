package com.example.appprotocolos_eq014.data

import com.example.appprotocolos_eq014.data.remote.ParticipanteResponse
import com.example.appprotocolos_eq014.data.remote.RecepcionResponse
import com.example.appprotocolos_eq014.data.remote.aEquipo
import com.example.appprotocolos_eq014.data.remote.aInstrumento
import com.example.appprotocolos_eq014.data.remote.aProtocolo
import com.example.appprotocolos_eq014.data.remote.aRequest
import com.example.appprotocolos_eq014.data.remote.aUsuario
import com.example.appprotocolos_eq014.data.remote.aVisita
import com.example.appprotocolos_eq014.data.remote.estadoDesde
import com.example.appprotocolos_eq014.data.remote.fechaHoraLocal
import com.example.appprotocolos_eq014.data.remote.resultadoDesde
import com.example.appprotocolos_eq014.model.catalogos.EstadoProtocolo
import com.example.appprotocolos_eq014.model.catalogos.ResultadoPrueba
import com.example.appprotocolos_eq014.model.entidades.Medicion
import com.example.appprotocolos_eq014.model.entidades.Prueba
import com.example.appprotocolos_eq014.model.reglas.TipoPrueba
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MapeoRespuestasTest {

    @Test
    fun funcionesDeApoyo_conviertenTextosDelServidor() {
        assertEquals("2026-12-01 10:00", fechaHoraLocal("2026-12-01T10:00:00"))
        assertNull(fechaHoraLocal(null))
        assertEquals(EstadoProtocolo.OBSERVADO, estadoDesde("OBSERVADO"))
        assertEquals(EstadoProtocolo.BORRADOR, estadoDesde("DESCONOCIDO"))
        assertEquals(ResultadoPrueba.APROBADO, resultadoDesde("APROBADO"))
        assertNull(resultadoDesde(null))
    }

    @Test
    fun visita_seConvierteConTecnicosYCierre() {
        val visita = DatosPrueba.visitaResponse(cerrada = true).aVisita()
        assertEquals("Matías Godoy Herrera", visita.tecnicos)
        assertEquals(listOf(1L), visita.participantes)
        assertEquals("2026-12-10 18:00", visita.fechaHoraCierre)
        assertEquals(2, visita.totalProtocolos)
        val sinTecnicos = DatosPrueba.visitaResponse(participantes = emptyList<ParticipanteResponse>()).aVisita()
        assertEquals("—", sinTecnicos.tecnicos)
    }

    @Test
    fun protocoloDetalle_seConvierteConPruebasHistorialYEvidencias() {
        val noRealizada = DatosPrueba.pruebaResponse(id = 11, elemento = "AT-T", realizada = false, resultado = null, mediciones = emptyList())
        val desconocida = DatosPrueba.pruebaResponse(id = 12, tipoPruebaId = 99)
        val sinValor = DatosPrueba.pruebaResponse(
            id = 13, elemento = "BT-T", resultado = "RECHAZADO",
            mediciones = listOf(DatosPrueba.medicionResponse(valor = null), DatosPrueba.medicionResponse(valor = 10.0))
        )
        val protocolo = DatosPrueba.protocoloDetalle(pruebas = listOf(DatosPrueba.pruebaResponse(), noRealizada, desconocida, sinValor)).aProtocolo()

        assertEquals(3, protocolo.pruebas.size)
        assertEquals(ResultadoPrueba.RECHAZADO, protocolo.resultadoGlobal)
        assertEquals(EstadoProtocolo.REGISTRADO_TERRENO, protocolo.estado)
        assertEquals("2026-12-01 10:00", protocolo.fechaHoraPrueba)
        assertEquals(2, protocolo.historialEstados.size)
        assertNull(protocolo.historialEstados.first().anterior)
        assertEquals(EstadoProtocolo.BORRADOR, protocolo.historialEstados[1].anterior)
        assertEquals(1, protocolo.evidencias.size)
        assertTrue(protocolo.evidencias.first().url.endsWith("/evidencias/3/archivo"))
        assertEquals(1, protocolo.pruebas.first { it.id == 13L }.mediciones.size)
        assertEquals(3, protocolo.pruebas.first { it.id == 10L }.mediciones.size)
    }

    @Test
    fun acta_ordenaProtocolosYAgregaRecepcion() {
        val acta = DatosPrueba.acta(
            protocolos = listOf(DatosPrueba.protocoloDetalle(id = "b", equipoTag = "TR-02"), DatosPrueba.protocoloDetalle(id = "a", equipoTag = "TR-01")),
            recepcion = RecepcionResponse("Marcela Fuentes", "13.871.905-7", "Jefa", "2026-12-10T18:00:00")
        ).aVisita()
        assertEquals(listOf("TR-01", "TR-02"), acta.protocolos.map { it.tagEquipo })
        assertEquals("2026-12-10 18:00", acta.recepcion?.fechaHora)
        assertNull(DatosPrueba.acta().aVisita().recepcion)
    }

    @Test
    fun protocoloResumen_equipoInstrumentoYUsuario() {
        val resumen = DatosPrueba.protocoloResumen(reemplazaA = "p-0").aProtocolo()
        assertEquals("p-0", resumen.reemplazaANumero)
        assertEquals(1500.0, resumen.lectura1Min!!, 0.0)
        assertEquals(ResultadoPrueba.APROBADO, resumen.resultadoGlobal)

        val equipo = DatosPrueba.equipoResponse(tensionKv = 13.2).aEquipo("Cliente")
        assertEquals("13,2 kV", equipo.tensiones)
        assertEquals("Cliente", equipo.clienteNombre)
        assertEquals("12 kV", DatosPrueba.equipoResponse(tensionKv = 12.0).aEquipo().tensiones)
        assertNull(DatosPrueba.equipoResponse(tensionKv = null).aEquipo().tensiones)

        val instrumento = DatosPrueba.instrumentoResponse().aInstrumento()
        assertEquals("2027-03-15", instrumento.fechaVencimiento)

        val usuario = DatosPrueba.usuarioResponse(id = 7, rolCodigo = "JEFE_TECNICO").aUsuario()
        assertEquals(7, usuario.id)
        assertEquals("JEFE_TECNICO", usuario.rolCodigo)
    }

    @Test
    fun prueba_seConvierteEnSolicitudSinParametrosCalculados() {
        val prueba = Prueba(
            tipo = TipoPrueba.AISLACION,
            elemento = "AT-BT",
            resultado = ResultadoPrueba.APROBADO,
            mediciones = listOf(
                Medicion(parametroId = 1, valor = 1500.0, unidad = "MΩ"),
                Medicion(parametroId = 0, valor = 2.4, unidad = "-")
            )
        )
        val solicitud = prueba.aRequest()
        assertEquals(1L, solicitud.tipoPruebaId)
        assertEquals("APROBADO", solicitud.resultado)
        assertEquals(1, solicitud.mediciones.size)
        assertNull(prueba.copy(resultado = null).aRequest().resultado)
    }
}
