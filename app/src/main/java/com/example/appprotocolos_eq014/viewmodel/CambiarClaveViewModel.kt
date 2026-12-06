package com.example.appprotocolos_eq014.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appprotocolos_eq014.data.remote.ErrorApi
import com.example.appprotocolos_eq014.model.uistate.CambiarClaveUiState
import com.example.appprotocolos_eq014.model.uistate.CambioClavePendiente
import com.example.appprotocolos_eq014.repository.UsuarioRepository
import com.example.appprotocolos_eq014.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CambiarClaveViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val pendiente: CambioClavePendiente,
    private val guardarSesion: (idUsuario: Long, codigoRol: String) -> Unit
) : ViewModel() {
    private val _uiState = MutableStateFlow(CambiarClaveUiState())
    val uiState: StateFlow<CambiarClaveUiState> = _uiState.asStateFlow()

    fun onNuevaCambia(valor: String) {
        _uiState.update { it.copy(nuevaContrasena = valor, errorNueva = null, errorGeneral = null) }
    }

    fun onConfirmacionCambia(valor: String) {
        _uiState.update { it.copy(confirmacion = valor, errorConfirmacion = null, errorGeneral = null) }
    }

    fun onAlternarVisibilidad() {
        _uiState.update { it.copy(contrasenaVisible = !it.contrasenaVisible) }
    }

    fun validar(): Boolean {
        val estado = _uiState.value
        val errorNueva = Validaciones.errorContrasena(estado.nuevaContrasena)
            ?: if (estado.nuevaContrasena == pendiente.claveTemporal) {
                "La nueva contraseña debe ser distinta a la clave temporal"
            } else {
                null
            }
        val errorConfirmacion = when {
            estado.confirmacion.isEmpty() -> "Repite la nueva contraseña"
            estado.confirmacion != estado.nuevaContrasena -> "Las contraseñas no coinciden"
            else -> null
        }
        _uiState.update { it.copy(errorNueva = errorNueva, errorConfirmacion = errorConfirmacion) }
        return errorNueva == null && errorConfirmacion == null
    }

    fun onGuardar() {
        if (_uiState.value.cargando || !validar()) return
        val nueva = _uiState.value.nuevaContrasena
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null) }
            try {
                usuarioRepository.cambiarContrasena(
                    idUsuario = pendiente.idUsuario,
                    correo = pendiente.correo,
                    actual = pendiente.claveTemporal,
                    nueva = nueva
                )
                guardarSesion(pendiente.idUsuario, pendiente.rolCodigo)
                _uiState.update { it.copy(cargando = false, cambioExitoso = true) }
            } catch (e: ErrorApi) {
                _uiState.update { it.copy(cargando = false, errorGeneral = e.message) }
            }
        }
    }
}
