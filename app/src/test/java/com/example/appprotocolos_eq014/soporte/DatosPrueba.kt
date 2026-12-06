package com.example.appprotocolos_eq014.soporte

import com.example.appprotocolos_eq014.data.remote.ActaResponse
import com.example.appprotocolos_eq014.data.remote.ComunaResponse
import com.example.appprotocolos_eq014.data.remote.EquipoResponse
import com.example.appprotocolos_eq014.data.remote.ErrorApi
import com.example.appprotocolos_eq014.data.remote.EvidenciaResponse
import com.example.appprotocolos_eq014.data.remote.HistorialResponse
import com.example.appprotocolos_eq014.data.remote.InstalacionResponse
import com.example.appprotocolos_eq014.data.remote.InstrumentoResponse
import com.example.appprotocolos_eq014.data.remote.MedicionAnteriorResponse
import com.example.appprotocolos_eq014.data.remote.MedicionResponse
import com.example.appprotocolos_eq014.data.remote.ParticipanteResponse
import com.example.appprotocolos_eq014.data.remote.ProtocoloDetalleResponse
import com.example.appprotocolos_eq014.data.remote.ProtocoloResumenResponse
import com.example.appprotocolos_eq014.data.remote.PruebaResponse
import com.example.appprotocolos_eq014.data.remote.RecepcionResponse
import com.example.appprotocolos_eq014.data.remote.TipoEquipoResponse
import com.example.appprotocolos_eq014.data.remote.UsuarioResponse
import com.example.appprotocolos_eq014.data.remote.VisitaResponse
import com.example.appprotocolos_eq014.model.catalogos.EstadoProtocolo
import com.example.appprotocolos_eq014.model.entidades.Equipo
import com.example.appprotocolos_eq014.model.entidades.Instrumento
import com.example.appprotocolos_eq014.model.entidades.Protocolo
import com.example.appprotocolos_eq014.model.entidades.Usuario
import com.example.appprotocolos_eq014.model.entidades.Visita
import java.time.LocalDate

object DatosPrueba {

    fun fechaEnDias(dias: Long): String = LocalDate.now().plusDays(dias).toString()

    fun errorApi(mensaje: String = "El servicio falló", codigo: Int = 500, campos: Map<String, String> = emptyMap()) =
        ErrorApi(mensaje, codigo, campos)

    fun usuario(
        id: Int = 1,
        rolCodigo: String = "TECNICO",
        rolNombre: String = "Técnico de terreno",
        nombre: String = "Matías Godoy Herrera",
        correo: String = "mgodoy@induztek.ejemplo",
        activo: Boolean = true,
        giro: String? = null,
        contactoNombre: String? = null,
        contactoCargo: String? = null,
        preguntaSeguridad: String? = null
    ) = Usuario(
        id = id,
        rolCodigo = rolCodigo,
        rolNombre = rolNombre,
        rut = "17.284.519-3",
        nombre = nombre,
        correo = correo,
        correoPersonal = correo,
        telefono = "+56 9 8123 4567",
        activo = activo,
        giro = giro,
        contactoNombre = contactoNombre,
        contactoCargo = contactoCargo,
        preguntaSeguridad = preguntaSeguridad
    )

    fun usuarioResponse(
        id: Long = 1,
        rolCodigo: String = "TECNICO",
        nombre: String = "Matías Godoy Herrera",
        activo: Boolean = true
    ) = UsuarioResponse(
        id = id,
        rolCodigo = rolCodigo,
        rolNombre = rolCodigo,
        rut = "17.284.519-3",
        nombre = nombre,
        correo = "mgodoy@induztek.ejemplo",
        correoPersonal = "mgodoy@induztek.ejemplo",
        telefono = "+56 9 8123 4567",
        activo = activo,
        tieneContrasena = true,
        giro = null,
        contactoNombre = null,
        contactoCargo = null
    )

    fun equipo(
        id: Long = 1,
        instalacionId: Long = 1,
        tipoEquipoId: Long = 1,
        tag: String = "TR-01",
        tensiones: String? = "12/0,4",
        corriente: Double? = null,
        maxContactos: Double? = null
    ) = Equipo(
        id = id,
        instalacionId = instalacionId,
        tipoEquipoId = tipoEquipoId,
        tag = tag,
        marca = "Rhona",
        modelo = "TR-1500",
        numeroSerie = "S-$id",
        potenciaKva = 1500.0,
        tensiones = tensiones,
        corriente = corriente,
        maxContactosUohm = maxContactos,
        tipoEquipoNombre = "Transformador",
        instalacionNombre = "Planta Lampa",
        clienteNombre = "Envasadora del Pacífico S.A."
    )

    fun instrumento(id: Long = 1, nombreTipo: String = "Megóhmetro 5 kV", venceEnDias: Long? = 200) = Instrumento(
        id = id,
        nombreTipo = nombreTipo,
        marca = "Megger",
        modelo = "MIT525",
        numeroSerie = "MIT-$id",
        fechaCalibracion = fechaEnDias(-100),
        fechaVencimiento = venceEnDias?.let { fechaEnDias(it) }
    )

    fun visita(
        id: Long = 6,
        instalacionId: Long = 1,
        fecha: String = fechaEnDias(0),
        tipoVisita: String = Visita.SOLO_PRUEBAS,
        cerrada: Boolean = false,
        protocolos: List<Protocolo> = emptyList()
    ) = Visita(
        id = id,
        numeroOt = "OT-2026-1215",
        instalacionId = instalacionId,
        fecha = fecha,
        tipoVisita = tipoVisita,
        ingenieroCargoId = 5,
        fechaHoraCierre = if (cerrada) "$fecha 18:00" else null,
        instalacionNombre = "Planta Lampa",
        clienteNombre = "Envasadora del Pacífico S.A.",
        protocolos = protocolos
    )

    fun protocolo(
        id: String = "p-1",
        numero: String = "PT-2026-00000001",
        estado: EstadoProtocolo = EstadoProtocolo.REGISTRADO_TERRENO,
        visitaId: Long = 6,
        equipoId: Long = 1,
        usuarioRegistraId: Long = 1,
        fechaHoraPrueba: String = "${fechaEnDias(0)} 10:00",
        lectura1Min: Double? = null,
        lectura10Min: Double? = null
    ) = Protocolo(
        id = id,
        numero = numero,
        visitaId = visitaId,
        equipoId = equipoId,
        usuarioRegistraId = usuarioRegistraId,
        fechaHoraPrueba = fechaHoraPrueba,
        estado = estado,
        numeroOt = "OT-2026-1215",
        tagEquipo = "TR-01",
        instalacionNombre = "Planta Lampa",
        clienteNombre = "Envasadora del Pacífico S.A.",
        tecnicoNombre = "Matías Godoy Herrera",
        lectura1Min = lectura1Min,
        lectura10Min = lectura10Min
    )

    fun visitaResponse(
        id: Long = 6,
        instalacionId: Long = 1,
        fecha: String = "2026-12-10",
        cerrada: Boolean = false,
        participantes: List<ParticipanteResponse> = listOf(ParticipanteResponse(1, "Matías Godoy Herrera"))
    ) = VisitaResponse(
        id = id,
        numeroOt = "OT-2026-1215",
        instalacionId = instalacionId,
        instalacionNombre = "Planta Lampa",
        clienteId = 8,
        clienteNombre = "Envasadora del Pacífico S.A.",
        fecha = fecha,
        tipoVisita = Visita.SOLO_PRUEBAS,
        tipoVisitaEtiqueta = "Solo pruebas",
        ingenieroCargoId = 5,
        ingenieroNombre = "Andrea Contreras Silva",
        participantes = participantes,
        cerrada = cerrada,
        fechaHoraCierre = if (cerrada) "2026-12-10T18:00:00" else null,
        totalProtocolos = 2,
        protocolosRegistrados = 1
    )

    fun equipoResponse(
        id: Long = 1,
        instalacionId: Long = 1,
        tag: String = "TR-01",
        tipoEquipoId: Long = 1,
        tensionKv: Double? = 12.0
    ) = EquipoResponse(
        id = id,
        instalacionId = instalacionId,
        instalacionNombre = "Planta Lampa",
        clienteId = 8,
        tag = tag,
        tipoEquipoId = tipoEquipoId,
        tipoEquipoNombre = "Transformador",
        clasificacion = "POTENCIA",
        marca = "Rhona",
        modelo = "TR-1500",
        numeroSerie = "S-$id",
        anio = 2015,
        observaciones = null,
        potenciaKva = 1500.0,
        tensionKv = tensionKv,
        corrienteA = null,
        maxContactosUohm = 80.0
    )

    fun instalacionResponse(id: Long = 1, clienteId: Long = 8, nombre: String = "Planta Lampa", cliente: String = "Envasadora del Pacífico S.A.") =
        InstalacionResponse(
            id = id,
            clienteId = clienteId,
            clienteNombre = cliente,
            nombre = nombre,
            ubicacion = null,
            comunaId = 1,
            comunaNombre = "Lampa",
            regionNombre = "Metropolitana",
            observacionesAcceso = null
        )

    fun comunaResponse(id: Long = 1, nombre: String = "Lampa") =
        ComunaResponse(id = id, nombre = nombre, regionId = 13, regionNombre = "Metropolitana")

    fun tipoEquipoResponse(id: Long = 1, nombre: String = "Transformador") =
        TipoEquipoResponse(id = id, nombre = nombre, clasificacion = "POTENCIA")

    fun instrumentoResponse(id: Long = 1, fechaVencimiento: String? = "2027-03-15") = InstrumentoResponse(
        id = id,
        nombreTipo = "Megóhmetro 5 kV",
        marca = "Megger",
        modelo = "MIT525",
        numeroSerie = "MIT-$id",
        fechaCalibracion = "2026-03-15",
        fechaVencimiento = fechaVencimiento,
        diasRestantes = 100,
        estado = "VIGENTE",
        estadoEtiqueta = "Vigente"
    )

    fun medicionResponse(codigo: String = "LECTURA_1MIN", parametroId: Long = 1, valor: Double? = 1500.0) = MedicionResponse(
        parametroId = parametroId,
        parametroCodigo = codigo,
        parametroNombre = codigo,
        valor = valor,
        unidad = "MΩ"
    )

    fun pruebaResponse(
        id: Long = 10,
        tipoPruebaId: Long = 1,
        elemento: String = "AT-BT",
        realizada: Boolean = true,
        resultado: String? = "APROBADO",
        mediciones: List<MedicionResponse> = listOf(
            medicionResponse("LECTURA_1MIN", 1, 1500.0),
            medicionResponse("LECTURA_10MIN", 2, 3600.0),
            medicionResponse("TENSION_PRUEBA", 3, 5.0)
        )
    ) = PruebaResponse(
        id = id,
        tipoPruebaId = tipoPruebaId,
        tipoPruebaCodigo = "AISLACION",
        tipoPruebaNombre = "Resistencia de aislación",
        elemento = elemento,
        momento = "UNICA",
        realizada = realizada,
        motivoNoRealizada = if (realizada) null else "Equipo energizado",
        instrumentoId = 1,
        resultado = resultado,
        comentario = "Sin novedad",
        ingresadoManualmente = false,
        mediciones = mediciones
    )

    fun protocoloDetalle(
        id: String = "p-1",
        estado: String = "REGISTRADO_TERRENO",
        usuarioRegistraId: Long = 1,
        equipoTag: String = "TR-01",
        pruebas: List<PruebaResponse> = listOf(pruebaResponse())
    ) = ProtocoloDetalleResponse(
        id = id,
        numero = "PT-2026-00000001",
        visitaId = 6,
        numeroOt = "OT-2026-1215",
        tipoVisita = Visita.SOLO_PRUEBAS,
        equipoId = 1,
        equipoTag = equipoTag,
        tipoEquipoNombre = "Transformador",
        instalacionNombre = "Planta Lampa",
        clienteNombre = "Envasadora del Pacífico S.A.",
        usuarioRegistraId = usuarioRegistraId,
        usuarioRegistraNombre = "Matías Godoy Herrera",
        fechaHoraPrueba = "2026-12-01T10:00:00",
        temperaturaC = 20.0,
        humedadPct = 45.0,
        descripcionMantenimiento = null,
        observaciones = "Sin observaciones",
        estado = estado,
        estadoEtiqueta = "Registrado en terreno",
        protocoloReemplazadoId = null,
        pruebas = pruebas,
        historial = listOf(
            HistorialResponse(null, "BORRADOR", 1, "Matías Godoy Herrera", "2026-12-01T10:00:00", null),
            HistorialResponse("BORRADOR", estado, 5, "Andrea Contreras Silva", "2026-12-01T11:00:00", "Revisar TTR")
        ),
        evidencias = listOf(
            EvidenciaResponse(3, "foto.jpg", "image/jpeg", 2048, "Placa", 1, "2026-12-01T10:30:00", "/evidencias/3/archivo")
        )
    )

    fun protocoloResumen(
        id: String = "p-1",
        numero: String = "PT-2026-00000001",
        equipoId: Long = 1,
        estado: String = "REGISTRADO_TERRENO",
        fecha: String = "2026-12-01T10:00:00",
        reemplazaA: String? = null,
        visitaId: Long = 6
    ) = ProtocoloResumenResponse(
        id = id,
        numero = numero,
        visitaId = visitaId,
        numeroOt = "OT-2026-1215",
        equipoId = equipoId,
        equipoTag = "TR-01",
        tipoEquipoNombre = "Transformador",
        instalacionNombre = "Planta Lampa",
        clienteNombre = "Envasadora del Pacífico S.A.",
        usuarioRegistraId = 1,
        usuarioRegistraNombre = "Matías Godoy Herrera",
        fechaHoraPrueba = fecha,
        estado = estado,
        estadoEtiqueta = estado,
        resultado = "APROBADO",
        lectura1Min = 1500.0,
        lectura10Min = 3600.0,
        protocoloReemplazadoId = reemplazaA
    )

    fun medicionAnterior(tipoPruebaId: Long = 1, elemento: String = "AT-BT", codigo: String = "LECTURA_1MIN", valor: Double? = 1000.0) =
        MedicionAnteriorResponse(
            tipoPruebaId = tipoPruebaId,
            elemento = elemento,
            protocoloNumero = "PT-2025-00000009",
            fechaHoraPrueba = "2025-12-01T10:00:00",
            parametroCodigo = codigo,
            valor = valor,
            unidad = "MΩ"
        )

    fun acta(
        protocolos: List<ProtocoloDetalleResponse> = listOf(protocoloDetalle()),
        recepcion: RecepcionResponse? = null
    ) = ActaResponse(visita = visitaResponse(), recepcion = recepcion, protocolos = protocolos)
}
