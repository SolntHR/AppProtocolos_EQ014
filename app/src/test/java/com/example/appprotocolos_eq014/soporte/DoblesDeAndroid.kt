package com.example.appprotocolos_eq014.soporte

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.net.Uri
import com.example.appprotocolos_eq014.data.SesionPreferencias
import com.example.appprotocolos_eq014.repository.FotoPerfilRepository

fun contextoVacio(): Context = ContextWrapper(null)

class SesionFalsa(var id: Long = 1, var rol: String? = "TECNICO") : SesionPreferencias(null) {
    var cerrada = false

    override fun guardarSesion(idUsuario: Long, codigoRol: String) {
        id = idUsuario
        rol = codigoRol
    }

    override fun leerIdUsuario(): Long = id

    override fun leerRolUsuario(): String? = rol

    override fun cerrarSesion() {
        cerrada = true
        id = -1
        rol = null
    }
}

class FotosFalsas(var ruta: String? = null) : FotoPerfilRepository(null) {
    val eliminadas = mutableListOf<String?>()

    override suspend fun leerDesdeGaleria(uri: Uri): Bitmap? = null

    override suspend fun guardar(idUsuario: Long, foto: Bitmap): String = "perfil_$idUsuario.jpg"

    override suspend fun cargar(ruta: String?): Bitmap? = null

    override fun rutaDe(idUsuario: Long): String? = ruta

    override suspend fun eliminar(ruta: String?) {
        eliminadas += ruta
    }
}
