package com.example.appprotocolos_eq014.data

import android.content.Context
import androidx.core.content.edit

open class SesionPreferencias(context: Context?) {

    private val prefs by lazy {
        requireNotNull(context).getSharedPreferences("sesion_induztek", Context.MODE_PRIVATE)
    }

    companion object {
        private const val CLAVE_ID_USUARIO = "id_usuario"
        private const val CLAVE_ROL_USUARIO = "rol_usuario"
        private const val SIN_SESION = -1L
    }

    open fun guardarSesion(idUsuario: Long, codigoRol: String) {
        prefs.edit {
            putLong(CLAVE_ID_USUARIO, idUsuario)
            putString(CLAVE_ROL_USUARIO, codigoRol)
        }
    }

    open fun leerIdUsuario(): Long = prefs.getLong(CLAVE_ID_USUARIO, SIN_SESION)

    open fun leerRolUsuario(): String? = prefs.getString(CLAVE_ROL_USUARIO, null)

    open fun cerrarSesion() {
        prefs.edit { clear() }
    }

}