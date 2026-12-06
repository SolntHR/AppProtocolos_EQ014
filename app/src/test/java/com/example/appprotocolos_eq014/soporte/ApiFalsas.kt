package com.example.appprotocolos_eq014.soporte

import com.example.appprotocolos_eq014.data.remote.ActaResponse
import com.example.appprotocolos_eq014.data.remote.CalibracionRequest
import com.example.appprotocolos_eq014.data.remote.CalibracionResponse
import com.example.appprotocolos_eq014.data.remote.CambioEstadoRequest
import com.example.appprotocolos_eq014.data.remote.ComunaResponse
import com.example.appprotocolos_eq014.data.remote.EquipoRequest
import com.example.appprotocolos_eq014.data.remote.EquipoResponse
import com.example.appprotocolos_eq014.data.remote.EvidenciaResponse
import com.example.appprotocolos_eq014.data.remote.IndicadoresResponse
import com.example.appprotocolos_eq014.data.remote.InstalacionApi
import com.example.appprotocolos_eq014.data.remote.InstalacionRequest
import com.example.appprotocolos_eq014.data.remote.InstalacionResponse
import com.example.appprotocolos_eq014.data.remote.InstrumentoApi
import com.example.appprotocolos_eq014.data.remote.InstrumentoRequest
import com.example.appprotocolos_eq014.data.remote.InstrumentoResponse
import com.example.appprotocolos_eq014.data.remote.MedicionAnteriorResponse
import com.example.appprotocolos_eq014.data.remote.ProtocoloApi
import com.example.appprotocolos_eq014.data.remote.ProtocoloDetalleResponse
import com.example.appprotocolos_eq014.data.remote.ProtocoloRequest
import com.example.appprotocolos_eq014.data.remote.ProtocoloResumenResponse
import com.example.appprotocolos_eq014.data.remote.RecepcionRequest
import com.example.appprotocolos_eq014.data.remote.RegionResponse
import com.example.appprotocolos_eq014.data.remote.TipoEquipoResponse
import com.example.appprotocolos_eq014.data.remote.VigenciaResponse
import com.example.appprotocolos_eq014.data.remote.VisitaRequest
import com.example.appprotocolos_eq014.data.remote.VisitaResponse
import okhttp3.MultipartBody
import retrofit2.Response

open class ApiFalsa {
    val fallas = mutableMapOf<String, Exception>()
    val llamadas = mutableListOf<String>()

    protected fun anotar(metodo: String) {
        llamadas += metodo
        fallas[metodo]?.let { throw it }
    }
}

class ProtocoloApiFalsa : ApiFalsa(), ProtocoloApi {
    var visitas: List<VisitaResponse> = listOf(DatosPrueba.visitaResponse())
    var acta: ActaResponse = DatosPrueba.acta()
    var resumenes: List<ProtocoloResumenResponse> = listOf(DatosPrueba.protocoloResumen())
    val detalles = mutableMapOf<String, ProtocoloDetalleResponse>()
    var indicadores = IndicadoresResponse(1, mapOf("REGISTRADO_TERRENO" to 1L), 2.0)
    var anteriores: List<MedicionAnteriorResponse> = emptyList()
    var guardado: ProtocoloDetalleResponse = DatosPrueba.protocoloDetalle(id = "p-nuevo")
    var ultimaVisita: VisitaRequest? = null
    var ultimaRecepcion: RecepcionRequest? = null
    var ultimoProtocolo: ProtocoloRequest? = null
    var ultimoCambioEstado: CambioEstadoRequest? = null
    var evidenciasSubidas = 0
    val evidenciasEliminadas = mutableListOf<Long>()
    val visitasEliminadas = mutableListOf<Long>()

    override suspend fun listarVisitas(usuarioId: Long, abiertas: Boolean?): Response<List<VisitaResponse>> {
        anotar("listarVisitas")
        return Response.success(visitas)
    }

    override suspend fun obtenerVisita(id: Long): VisitaResponse {
        anotar("obtenerVisita")
        return visitas.firstOrNull { it.id == id } ?: DatosPrueba.visitaResponse(id = id)
    }

    override suspend fun crearVisita(datos: VisitaRequest): VisitaResponse {
        anotar("crearVisita")
        ultimaVisita = datos
        return DatosPrueba.visitaResponse(id = 20)
    }

    override suspend fun actualizarVisita(id: Long, datos: VisitaRequest): VisitaResponse {
        anotar("actualizarVisita")
        ultimaVisita = datos
        return DatosPrueba.visitaResponse(id = id)
    }

    override suspend fun eliminarVisita(id: Long, usuarioId: Long): Response<Unit> {
        anotar("eliminarVisita")
        visitasEliminadas += id
        return Response.success(Unit)
    }

    override suspend fun registrarRecepcion(id: Long, datos: RecepcionRequest): VisitaResponse {
        anotar("registrarRecepcion")
        ultimaRecepcion = datos
        return DatosPrueba.visitaResponse(id = id, cerrada = true)
    }

    override suspend fun acta(id: Long, usuarioId: Long): ActaResponse {
        anotar("acta")
        return acta
    }

    override suspend fun listarProtocolos(
        estado: String?,
        equipoId: Long?,
        visitaId: Long?,
        usuarioId: Long?
    ): Response<List<ProtocoloResumenResponse>> {
        anotar("listarProtocolos")
        return Response.success(resumenes.filter { visitaId == null || it.visitaId == visitaId })
    }

    override suspend fun indicadores(): IndicadoresResponse {
        anotar("indicadores")
        return indicadores
    }

    override suspend fun obtenerProtocolo(id: String): ProtocoloDetalleResponse {
        anotar("obtenerProtocolo")
        return detalles[id] ?: DatosPrueba.protocoloDetalle(id = id)
    }

    override suspend fun crearProtocolo(datos: ProtocoloRequest): ProtocoloDetalleResponse {
        anotar("crearProtocolo")
        ultimoProtocolo = datos
        return guardado
    }

    override suspend fun actualizarProtocolo(id: String, datos: ProtocoloRequest): ProtocoloDetalleResponse {
        anotar("actualizarProtocolo")
        ultimoProtocolo = datos
        return guardado.copy(id = id)
    }

    override suspend fun subirEvidencia(id: String, usuarioId: Long, archivo: MultipartBody.Part): EvidenciaResponse {
        anotar("subirEvidencia")
        evidenciasSubidas++
        return EvidenciaResponse(evidenciasSubidas.toLong(), "foto.jpg", "image/jpeg", 10, null, usuarioId, "2026-12-01T10:00:00", "/evidencias/1/archivo")
    }

    override suspend fun eliminarEvidencia(id: Long, usuarioId: Long): Response<Unit> {
        anotar("eliminarEvidencia")
        evidenciasEliminadas += id
        return Response.success(Unit)
    }

    override suspend fun cambiarEstado(id: String, datos: CambioEstadoRequest): ProtocoloDetalleResponse {
        anotar("cambiarEstado")
        ultimoCambioEstado = datos
        return detalles[id] ?: DatosPrueba.protocoloDetalle(id = id)
    }

    override suspend fun historialEquipo(equipoId: Long): Response<List<ProtocoloResumenResponse>> {
        anotar("historialEquipo")
        return Response.success(resumenes.filter { it.equipoId == equipoId })
    }

    override suspend fun medicionesAnteriores(
        equipoId: Long,
        antesDe: String?,
        excluir: String?
    ): Response<List<MedicionAnteriorResponse>> {
        anotar("medicionesAnteriores")
        return Response.success(anteriores)
    }
}

class InstalacionApiFalsa : ApiFalsa(), InstalacionApi {
    var instalaciones: List<InstalacionResponse> = listOf(DatosPrueba.instalacionResponse())
    var equipos: List<EquipoResponse> = listOf(DatosPrueba.equipoResponse())
    var tipos: List<TipoEquipoResponse> = listOf(
        DatosPrueba.tipoEquipoResponse(1, "Transformador"),
        DatosPrueba.tipoEquipoResponse(2, "Interruptor")
    )
    var comunas: List<ComunaResponse> = listOf(DatosPrueba.comunaResponse())
    var ultimoEquipo: EquipoRequest? = null
    var ultimaInstalacion: InstalacionRequest? = null

    override suspend fun regiones(): Response<List<RegionResponse>> {
        anotar("regiones")
        return Response.success(listOf(RegionResponse(13, "Metropolitana")))
    }

    override suspend fun comunasDeRegion(id: Long): Response<List<ComunaResponse>> {
        anotar("comunasDeRegion")
        return Response.success(comunas)
    }

    override suspend fun comunas(regionId: Long?): Response<List<ComunaResponse>> {
        anotar("comunas")
        return Response.success(comunas)
    }

    override suspend fun tiposEquipo(): Response<List<TipoEquipoResponse>> {
        anotar("tiposEquipo")
        return Response.success(tipos)
    }

    override suspend fun tipoEquipo(id: Long): TipoEquipoResponse {
        anotar("tipoEquipo")
        return tipos.first { it.id == id }
    }

    override suspend fun listarInstalaciones(clienteId: Long?): Response<List<InstalacionResponse>> {
        anotar("listarInstalaciones")
        return Response.success(instalaciones.filter { clienteId == null || it.clienteId == clienteId })
    }

    override suspend fun obtenerInstalacion(id: Long): InstalacionResponse {
        anotar("obtenerInstalacion")
        return instalaciones.first { it.id == id }
    }

    override suspend fun equiposDeInstalacion(id: Long): Response<List<EquipoResponse>> {
        anotar("equiposDeInstalacion")
        return Response.success(equipos.filter { it.instalacionId == id })
    }

    override suspend fun crearInstalacion(datos: InstalacionRequest): InstalacionResponse {
        anotar("crearInstalacion")
        ultimaInstalacion = datos
        return DatosPrueba.instalacionResponse(id = 40, clienteId = datos.clienteId, nombre = datos.nombre)
    }

    override suspend fun actualizarInstalacion(id: Long, datos: InstalacionRequest): InstalacionResponse {
        anotar("actualizarInstalacion")
        ultimaInstalacion = datos
        return DatosPrueba.instalacionResponse(id = id)
    }

    override suspend fun listarEquipos(
        instalacionId: Long?,
        clienteId: Long?,
        tipoEquipoId: Long?
    ): Response<List<EquipoResponse>> {
        anotar("listarEquipos")
        return Response.success(
            equipos.filter {
                (instalacionId == null || it.instalacionId == instalacionId) &&
                        (clienteId == null || it.clienteId == clienteId) &&
                        (tipoEquipoId == null || it.tipoEquipoId == tipoEquipoId)
            }
        )
    }

    override suspend fun obtenerEquipo(id: Long): EquipoResponse {
        anotar("obtenerEquipo")
        return equipos.firstOrNull { it.id == id } ?: DatosPrueba.equipoResponse(id = id)
    }

    override suspend fun crearEquipo(datos: EquipoRequest): EquipoResponse {
        anotar("crearEquipo")
        ultimoEquipo = datos
        return DatosPrueba.equipoResponse(id = 30, tag = datos.tag)
    }

    override suspend fun actualizarEquipo(id: Long, datos: EquipoRequest): EquipoResponse {
        anotar("actualizarEquipo")
        ultimoEquipo = datos
        return DatosPrueba.equipoResponse(id = id, tag = datos.tag)
    }
}

class InstrumentoApiFalsa : ApiFalsa(), InstrumentoApi {
    var instrumentos: List<InstrumentoResponse> = listOf(DatosPrueba.instrumentoResponse())
    var ultimaCalibracion: CalibracionRequest? = null

    override suspend fun listar(estado: String?): Response<List<InstrumentoResponse>> {
        anotar("listar")
        return Response.success(instrumentos)
    }

    override suspend fun obtener(id: Long): InstrumentoResponse {
        anotar("obtener")
        return instrumentos.first { it.id == id }
    }

    override suspend fun crear(datos: InstrumentoRequest): InstrumentoResponse {
        anotar("crear")
        return DatosPrueba.instrumentoResponse(id = 50)
    }

    override suspend fun actualizar(id: Long, datos: InstrumentoRequest): InstrumentoResponse {
        anotar("actualizar")
        return DatosPrueba.instrumentoResponse(id = id)
    }

    override suspend fun calibraciones(id: Long): Response<List<CalibracionResponse>> {
        anotar("calibraciones")
        return Response.success(emptyList())
    }

    override suspend fun registrarCalibracion(id: Long, datos: CalibracionRequest): CalibracionResponse {
        anotar("registrarCalibracion")
        ultimaCalibracion = datos
        return CalibracionResponse(9, id, datos.fechaCalibracion, datos.fechaVencimiento, datos.certificado)
    }

    override suspend fun vigencia(id: Long, fecha: String?): VigenciaResponse {
        anotar("vigencia")
        return VigenciaResponse(id, fecha.orEmpty(), true, null)
    }
}
