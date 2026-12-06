package com.example.appprotocolos_eq014.model.uistate

data class CambiarClaveUiState(
    val nuevaContrasena: String = "",
    val confirmacion: String = "",
    val contrasenaVisible: Boolean = false,
    val errorNueva: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val cambioExitoso: Boolean = false
)
