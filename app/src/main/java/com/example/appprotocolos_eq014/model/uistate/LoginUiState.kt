package com.example.appprotocolos_eq014.model.uistate

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val contrasenaVisible: Boolean = false,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val isLoading: Boolean = false,
    val loginExitoso: Boolean = false,
    val cambioClavePendiente: CambioClavePendiente? = null
)

data class CambioClavePendiente(
    val idUsuario: Long,
    val correo: String,
    val rolCodigo: String,
    val claveTemporal: String
)