package com.example.appprotocolos_eq014.data

import com.example.appprotocolos_eq014.data.remote.ActualizarUsuarioRequest
import com.example.appprotocolos_eq014.data.remote.CambiarActivoRequest
import com.example.appprotocolos_eq014.data.remote.CambiarContrasenaRequest
import com.example.appprotocolos_eq014.data.remote.CambiarPreguntaRequest
import com.example.appprotocolos_eq014.data.remote.CambiarRolRequest
import com.example.appprotocolos_eq014.data.remote.CrearUsuarioRequest
import com.example.appprotocolos_eq014.data.remote.LoginRequest
import com.example.appprotocolos_eq014.data.remote.MensajeResponse
import com.example.appprotocolos_eq014.data.remote.RegistroRequest
import com.example.appprotocolos_eq014.data.remote.RegistroResponse
import com.example.appprotocolos_eq014.data.remote.RestablecerConCodigoRequest
import com.example.appprotocolos_eq014.data.remote.RestablecerConPreguntaRequest
import com.example.appprotocolos_eq014.data.remote.SolicitarCodigoRequest
import com.example.appprotocolos_eq014.data.remote.UsuarioApi
import com.example.appprotocolos_eq014.data.remote.UsuarioResponse
import com.example.appprotocolos_eq014.data.remote.VerificarCodigoRequest
import com.example.appprotocolos_eq014.data.remote.VerificarPreguntaRequest
import com.example.appprotocolos_eq014.soporte.ApiFalsa
import com.example.appprotocolos_eq014.soporte.DatosPrueba
import retrofit2.Response

class FakeUsuarioApi : ApiFalsa(), UsuarioApi {

    var ultimaSolicitudCambioRol: CambiarRolRequest? = null
    var ultimaSolicitudCodigo: SolicitarCodigoRequest? = null
    var ultimaVerificacionCodigo: VerificarCodigoRequest? = null
    var ultimoRestablecimientoCodigo: RestablecerConCodigoRequest? = null
    var ultimaVerificacionPregunta: VerificarPreguntaRequest? = null
    var ultimoRestablecimientoPregunta: RestablecerConPreguntaRequest? = null
    var ultimoCambioContrasena: Pair<Long, CambiarContrasenaRequest>? = null
    var debeCambiarContrasena = false
    var ultimoCambioPregunta: Pair<Long, CambiarPreguntaRequest>? = null

    private val jefe = UsuarioResponse(
        7, "JEFE_TECNICO", "Jefe técnico", "13.871.905-7", "Ricardo Espinoza Lagos",
        "respinoza@induztek.ejemplo", "respinoza@induztek.ejemplo", "+56 9 9345 1187",
        true, true, null, null, null
    )

    var usuarios: List<UsuarioResponse> = listOf(jefe)
    var ultimoRegistro: RegistroRequest? = null
    var ultimaCreacion: CrearUsuarioRequest? = null
    var ultimaActualizacion: ActualizarUsuarioRequest? = null
    var ultimoCambioActivo: Pair<Long, Boolean>? = null

    override suspend fun login(datos: LoginRequest): UsuarioResponse {
        anotar("login")
        return jefe.copy(debeCambiarContrasena = debeCambiarContrasena)
    }

    override suspend fun registrar(datos: RegistroRequest): RegistroResponse {
        anotar("registrar")
        ultimoRegistro = datos
        return RegistroResponse(20, "atorres@induztek.ejemplo", "PENDIENTE_ASIGNACION_ROL", "Pendiente")
    }

    override suspend fun preguntas(): List<String> {
        anotar("preguntas")
        return listOf("¿Cuál es tu comida favorita?")
    }

    override suspend fun listar(rol: String?, activo: Boolean?, buscar: String?): Response<List<UsuarioResponse>> {
        anotar("listar")
        return Response.success(
            usuarios.filter {
                (rol == null || it.rolCodigo == rol) &&
                        (activo == null || it.activo == activo) &&
                        (buscar == null || it.nombre.contains(buscar, ignoreCase = true))
            }
        )
    }

    override suspend fun obtener(id: Long): UsuarioResponse {
        anotar("obtener")
        return usuarios.firstOrNull { it.id == id } ?: jefe.copy(id = id)
    }

    override suspend fun crear(datos: CrearUsuarioRequest): UsuarioResponse {
        anotar("crear")
        ultimaCreacion = datos
        return DatosPrueba.usuarioResponse(id = 12, rolCodigo = datos.rol, nombre = datos.nombre)
    }

    override suspend fun actualizar(id: Long, datos: ActualizarUsuarioRequest): UsuarioResponse {
        anotar("actualizar")
        ultimaActualizacion = datos
        return DatosPrueba.usuarioResponse(id = id, nombre = datos.nombre)
    }

    override suspend fun cambiarRol(id: Long, datos: CambiarRolRequest): UsuarioResponse {
        anotar("cambiarRol")
        ultimaSolicitudCambioRol = datos
        return jefe.copy(id = id, rolCodigo = datos.rol)
    }
    override suspend fun cambiarActivo(id: Long, datos: CambiarActivoRequest): UsuarioResponse {
        anotar("cambiarActivo")
        ultimoCambioActivo = id to datos.activo
        return DatosPrueba.usuarioResponse(id = id, activo = datos.activo)
    }
    override suspend fun cambiarContrasena(id: Long, datos: CambiarContrasenaRequest): Response<Unit> {
        anotar("cambiarContrasena")
        ultimoCambioContrasena = id to datos
        return Response.success(Unit)
    }
    override suspend fun cambiarPregunta(id: Long, datos: CambiarPreguntaRequest): UsuarioResponse {
        anotar("cambiarPregunta")
        ultimoCambioPregunta = id to datos
        return jefe.copy(id = id, preguntaSeguridad = datos.pregunta)
    }

    override suspend fun verificarPregunta(datos: VerificarPreguntaRequest): Response<Unit> {
        anotar("verificarPregunta")
        ultimaVerificacionPregunta = datos
        return Response.success(Unit)
    }

    override suspend fun restablecerConPregunta(datos: RestablecerConPreguntaRequest): Response<Unit> {
        anotar("restablecerConPregunta")
        ultimoRestablecimientoPregunta = datos
        return Response.success(Unit)
    }

    override suspend fun solicitarCodigo(datos: SolicitarCodigoRequest): MensajeResponse {
        anotar("solicitarCodigo")
        ultimaSolicitudCodigo = datos
        return MensajeResponse("Código enviado")
    }

    override suspend fun verificarCodigo(datos: VerificarCodigoRequest): Response<Unit> {
        anotar("verificarCodigo")
        ultimaVerificacionCodigo = datos
        return Response.success(Unit)
    }

    override suspend fun restablecerConCodigo(datos: RestablecerConCodigoRequest): Response<Unit> {
        anotar("restablecerConCodigo")
        ultimoRestablecimientoCodigo = datos
        return Response.success(Unit)
    }
}
