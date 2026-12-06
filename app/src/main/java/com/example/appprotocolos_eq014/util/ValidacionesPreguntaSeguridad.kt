package com.example.appprotocolos_eq014.util

import com.example.appprotocolos_eq014.model.uistate.PreguntasSeguridad

data class ErroresPreguntaSeguridad(
    val pregunta: String? = null,
    val respuesta: String? = null,
    val contrasena: String? = null
) {
    val hayErrores: Boolean
        get() = pregunta != null || respuesta != null || contrasena != null
}

object ValidacionesPreguntaSeguridad {

    private const val LARGO_MAXIMO_RESPUESTA = 100

    fun validar(pregunta: String?, respuesta: String, contrasenaActual: String) = ErroresPreguntaSeguridad(
        pregunta = if (pregunta != null && pregunta in PreguntasSeguridad.lista) null
        else "Selecciona una pregunta de seguridad",
        respuesta = when {
            respuesta.isBlank() -> "Ingresa tu respuesta de seguridad"
            respuesta.trim().length > LARGO_MAXIMO_RESPUESTA -> "La respuesta no puede superar los 100 caracteres"
            else -> null
        },
        contrasena = if (contrasenaActual.isEmpty()) "Ingresa tu contraseña actual para confirmar" else null
    )
}
