package com.example.appprotocolos_eq014.repository

import com.example.appprotocolos_eq014.data.FakeUsuarioApi
import com.example.appprotocolos_eq014.model.catalogos.EstadoProtocolo
import com.example.appprotocolos_eq014.model.catalogos.ResultadoPrueba
import com.example.appprotocolos_eq014.model.entidades.Equipo
import com.example.appprotocolos_eq014.model.entidades.Instalacion
import com.example.appprotocolos_eq014.model.entidades.Medicion
import com.example.appprotocolos_eq014.model.entidades.Protocolo
import com.example.appprotocolos_eq014.model.entidades.Prueba
import com.example.appprotocolos_eq014.model.reglas.TipoPrueba
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import com.example.appprotocolos_eq014.soporte.InstalacionApiFalsa
import com.example.appprotocolos_eq014.soporte.InstrumentoApiFalsa
import com.example.appprotocolos_eq014.soporte.ProtocoloApiFalsa
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoriosTest {

    private val protocoloApi = ProtocoloApiFalsa()
    private val instalacionApi = InstalacionApiFalsa()
    private val instrumentoApi = InstrumentoApiFalsa()
    private val usuarioApi = FakeUsuarioApi()
    private val protocolos = ProtocoloRepository(protocoloApi, instalacionApi, instrumentoApi, usuarioApi)

    @Test
    fun usuarios_registroListadoCreacionYEdicion() = runBlocking {
        val repository = UsuarioRepository(usuarioApi)
        usuarioApi.usuarios = listOf(
            DatosPrueba.usuarioResponse(id = 1, nombre = "Matías Godoy"),
            DatosPrueba.usuarioResponse(id = 2, nombre = "Javiera Tapia", activo = false)
        )

        val registro = repository.registrar(
            SolicitudRegistroUsuario("Ana Torres", "159063348", "+56 9 1234 5678", "ana@gmail.com", "¿Cuál es tu comida favorita?", "pizza")
        )
        assertEquals(ResultadoRegistroUsuario.Creado("atorres@induztek.ejemplo"), registro)
        assertEquals("ana@gmail.com", usuarioApi.ultimoRegistro?.correoPersonal)

        assertEquals(2, repository.listarUsuarios().size)
        assertEquals(listOf("Javiera Tapia"), repository.listarUsuarios(" tapia ").map { it.nombre })
        assertEquals(2, repository.obtenerPorId(2).id)

        repository.crearUsuario("CLIENTE", "Minera Sur", "15906334-8", " contacto@minerasur.cl ", "+56 9 1111 2222", "Luis Vera", "Gerente")
        assertEquals("contacto@minerasur.cl", usuarioApi.ultimaCreacion?.correoPersonal)
        repository.actualizarPerfil(12, "Minera Sur", "15906334-8", "+56 9 1111 2222", "Minería", "Luis Vera", "Gerente")
        assertEquals("Minería", usuarioApi.ultimaActualizacion?.giro)
        assertFalse(repository.cambiarActivo(12, false).activo)
        assertEquals(12L to false, usuarioApi.ultimoCambioActivo)
    }

    @Test
    fun catalogo_equiposDelClienteOrdenadosConSuCliente() = runBlocking {
        instalacionApi.equipos = listOf(DatosPrueba.equipoResponse(id = 2, tag = "TR-02"), DatosPrueba.equipoResponse(id = 1, tag = "TR-01"))
        val repository = CatalogoRepository(instalacionApi)

        val equipos = repository.obtenerEquiposPorCliente(8)

        assertEquals(listOf("TR-01", "TR-02"), equipos.map { it.tag })
        assertEquals("Envasadora del Pacífico S.A.", equipos.first().clienteNombre)
    }

    @Test
    fun instrumentos_ordenaPorVencimientoYRegistraCalibracion() = runBlocking {
        instrumentoApi.instrumentos = listOf(
            DatosPrueba.instrumentoResponse(id = 1, fechaVencimiento = null),
            DatosPrueba.instrumentoResponse(id = 2, fechaVencimiento = "2027-01-01"),
            DatosPrueba.instrumentoResponse(id = 3, fechaVencimiento = "2026-01-01")
        )
        val repository = InstrumentoRepository(instrumentoApi)

        assertEquals(listOf(3L, 2L, 1L), repository.listarConCalibracion().map { it.id })
        repository.registrarCalibracion(2, "2026-12-01", "2027-12-01")
        assertEquals("2027-12-01", instrumentoApi.ultimaCalibracion?.fechaVencimiento)
    }

    @Test
    fun registroCatalogo_opcionesBusquedasYCreaciones() = runBlocking {
        instalacionApi.instalaciones = listOf(
            DatosPrueba.instalacionResponse(id = 2, nombre = "Planta Norte", cliente = "Minera"),
            DatosPrueba.instalacionResponse()
        )
        instalacionApi.comunas = listOf(DatosPrueba.comunaResponse(2, "Quilicura"), DatosPrueba.comunaResponse(1, "Lampa"))
        usuarioApi.usuarios = listOf(
            DatosPrueba.usuarioResponse(id = 9, rolCodigo = "CLIENTE", nombre = "Sanitaria"),
            DatosPrueba.usuarioResponse(id = 8, rolCodigo = "CLIENTE", nombre = "Envasadora")
        )
        val repository = RegistroCatalogoRepository(instalacionApi, usuarioApi, protocoloApi)

        assertEquals("Planta Lampa · Envasadora del Pacífico S.A.", repository.instalaciones().first().nombre)
        assertEquals(listOf(1L, 2L), repository.tiposEquipo().map { it.id })
        assertEquals("Envasadora", repository.clientes().first().nombre)
        assertEquals("Lampa · Metropolitana", repository.comunas().first().nombre)
        assertEquals("TR-01", repository.buscarEquipo(1, "tr-01")?.tag)
        assertNull(repository.buscarEquipo(1, "TR-99"))
        assertEquals(30L, repository.crearEquipo(Equipo(instalacionId = 1, tipoEquipoId = 1, tag = "TR-05", tensiones = "12,5")))
        assertEquals(12.5, instalacionApi.ultimoEquipo!!.tensionKv!!, 0.0)
        assertTrue(repository.existeInstalacion(8, " planta lampa "))
        assertFalse(repository.existeInstalacion(8, "Otra"))
        assertEquals(40L, repository.crearInstalacion(Instalacion(clienteId = 8, nombre = "Planta Sur", comunaId = 1)))
        assertEquals("Planta Sur", instalacionApi.ultimaInstalacion?.nombre)
    }

    @Test
    fun registroCatalogo_visitasCerradasDelCliente() = runBlocking {
        protocoloApi.visitas = listOf(DatosPrueba.visitaResponse(id = 1, fecha = "2026-10-01"), DatosPrueba.visitaResponse(id = 2, fecha = "2026-11-01"))
        val repository = RegistroCatalogoRepository(instalacionApi, usuarioApi, protocoloApi)

        assertEquals(listOf(2L, 1L), repository.visitasCerradasDeCliente(8).map { it.id })
        assertTrue(repository.visitaEsDeCliente(1, 8))
        assertFalse(repository.visitaEsDeCliente(5, 8))
    }

    @Test
    fun visitas_ordenConsultaYOperaciones() = runBlocking {
        protocoloApi.visitas = listOf(
            DatosPrueba.visitaResponse(id = 1, fecha = "2026-12-01", cerrada = true),
            DatosPrueba.visitaResponse(id = 2, fecha = "2026-11-01"),
            DatosPrueba.visitaResponse(id = 3, fecha = "2026-12-05")
        )
        val repository = VisitaRepository(protocoloApi)

        assertEquals(listOf(3L, 2L, 1L), repository.visitasDeUsuario(1).map { it.id })
        assertEquals(2L, repository.obtenerVisita(2).id)
        assertEquals(1, repository.obtenerActa(6, 1).protocolos.size)
        assertEquals(20L, repository.crearVisita(5, "OT-2026-0001", 1, "2026-12-10", "SOLO_PRUEBAS", 5, listOf(1L, 2L)))
        assertEquals(listOf(1L, 2L), protocoloApi.ultimaVisita?.participantes)
        assertEquals(20L, repository.actualizarVisita(20, 5, "OT-2026-0001", 1, "2026-12-11", "SOLO_PRUEBAS", 5, listOf(1L)))
        repository.eliminarVisita(20, 5)
        repository.registrarRecepcion(20, "Marcela Fuentes", "13.871.905-7", "Jefa")
        assertEquals(listOf(20L), protocoloApi.visitasEliminadas)
        assertEquals("Jefa", protocoloApi.ultimaRecepcion?.receptorCargo)
    }

    @Test
    fun protocolos_listarConReemplazosEIndicadores() = runBlocking {
        protocoloApi.resumenes = listOf(
            DatosPrueba.protocoloResumen(id = "viejo", numero = "PT-1", fecha = "2026-11-01T10:00:00", estado = "ANULADO"),
            DatosPrueba.protocoloResumen(id = "nuevo", numero = "PT-2", fecha = "2026-12-01T10:00:00", reemplazaA = "viejo"),
            DatosPrueba.protocoloResumen(id = "otro", numero = "PT-3", fecha = "2026-11-15T10:00:00", reemplazaA = "externo")
        )

        val lista = protocolos.listar()

        assertEquals(listOf("PT-2", "PT-3", "PT-1"), lista.map { it.numero })
        assertEquals("PT-1", lista.first { it.id == "nuevo" }.reemplazaANumero)
        assertEquals("PT-2", lista.first { it.id == "viejo" }.reemplazadoPorNumero)
        assertEquals("externo", lista.first { it.id == "otro" }.reemplazaANumero)
        assertEquals(2.0, protocolos.promedioDiasFormalizacion()!!, 0.0)
        assertEquals(3, protocolos.historialEquipo(1).size)
    }

    @Test
    fun protocolos_detalleConInstrumentoCalculoYComparacion() = runBlocking {
        protocoloApi.detalles["p-1"] = DatosPrueba.protocoloDetalle(
            pruebas = listOf(DatosPrueba.pruebaResponse(), DatosPrueba.pruebaResponse(id = 11, elemento = "AT-T", realizada = false, mediciones = emptyList()))
        )
        protocoloApi.anteriores = listOf(
            DatosPrueba.medicionAnterior(codigo = "LECTURA_1MIN", valor = 1000.0),
            DatosPrueba.medicionAnterior(codigo = "LECTURA_10MIN", valor = null),
            DatosPrueba.medicionAnterior(elemento = "AT-T", valor = 900.0)
        )

        val detalle = protocolos.detalle("p-1")

        val realizada = detalle.pruebas.first { it.elemento == "AT-BT" }
        assertEquals("Megger MIT525", realizada.instrumentoNombre)
        assertEquals("IP = 2,4", realizada.calculo)
        assertEquals(1, realizada.comparaciones.size)
        assertTrue(detalle.pruebas.first { it.elemento == "AT-T" }.comparaciones.isEmpty())
    }

    @Test
    fun protocolos_consultasParaElFormulario() = runBlocking {
        protocoloApi.resumenes = listOf(
            DatosPrueba.protocoloResumen(id = "actual", equipoId = 1),
            DatosPrueba.protocoloResumen(id = "otro", equipoId = 2)
        )
        instalacionApi.equipos = listOf(
            DatosPrueba.equipoResponse(id = 3, tag = "TR-03"),
            DatosPrueba.equipoResponse(id = 2),
            DatosPrueba.equipoResponse(id = 1, tag = "TR-00")
        )

        assertEquals("Ricardo Espinoza Lagos", protocolos.nombreUsuario(7))
        assertEquals(1, protocolos.visitasAbiertas(1).size)
        assertEquals(6L, protocolos.visita(6).id)
        assertEquals(1, protocolos.instrumentos().size)
        assertEquals(listOf("TR-00", "TR-03"), protocolos.equiposDisponibles(6, 1, "actual").map { it.tag })
        assertTrue(protocolos.medicionesAnteriores(1, null, "2026-12-01 10:00").isEmpty())
    }

    @Test
    fun protocolos_cambiarEstadoGuardarYEvidencias() = runBlocking {
        protocolos.cambiarEstado("p-1", EstadoProtocolo.OBSERVADO, 5, "  ")
        assertEquals("OBSERVADO", protocoloApi.ultimoCambioEstado?.estado)
        assertNull(protocoloApi.ultimoCambioEstado?.motivo)

        val prueba = Prueba(
            tipo = TipoPrueba.AISLACION, elemento = "AT-BT", resultado = ResultadoPrueba.APROBADO,
            mediciones = listOf(Medicion(parametroId = 1, valor = 1500.0, unidad = "MΩ"))
        )
        val datos = Protocolo(visitaId = 6, equipoId = 1, descripcionMantenimiento = " ", observaciones = " Ok ", pruebas = listOf(prueba))

        assertEquals("p-nuevo", protocolos.guardar(datos, 1, registrar = true).id)
        assertNull(protocoloApi.ultimoProtocolo?.descripcionMantenimiento)
        assertEquals("Ok", protocoloApi.ultimoProtocolo?.observaciones)
        assertEquals(1, protocoloApi.ultimoProtocolo?.pruebas?.size)
        assertEquals("p-1", protocolos.guardar(datos.copy(id = "p-1"), 1, registrar = false).id)
        assertEquals(false, protocoloApi.ultimoProtocolo?.registrar)

        protocolos.subirEvidencia("p-1", 1, byteArrayOf(1, 2, 3))
        protocolos.eliminarEvidencia(5, 1)
        assertEquals(1, protocoloApi.evidenciasSubidas)
        assertEquals(listOf(5L), protocoloApi.evidenciasEliminadas)
    }
}
