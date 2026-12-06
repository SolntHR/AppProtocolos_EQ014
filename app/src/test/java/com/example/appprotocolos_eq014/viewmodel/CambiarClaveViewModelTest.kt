package com.example.appprotocolos_eq014.viewmodel

import com.example.appprotocolos_eq014.data.FakeUsuarioApi
import com.example.appprotocolos_eq014.model.uistate.CambioClavePendiente
import com.example.appprotocolos_eq014.repository.UsuarioRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CambiarClaveViewModelTest {

    private lateinit var api: FakeUsuarioApi
    private lateinit var viewModel: CambiarClaveViewModel
    private var sesionGuardada = false

    @Before
    fun preparar() {
        api = FakeUsuarioApi()
        sesionGuardada = false
        viewModel = CambiarClaveViewModel(
            usuarioRepository = UsuarioRepository(api),
            pendiente = CambioClavePendiente(
                idUsuario = 25L,
                correo = "vmunoz@induztek.ejemplo",
                rolCodigo = "TECNICO",
                claveTemporal = "Kp7#mX4qR2"
            ),
            guardarSesion = { _, _ -> sesionGuardada = true }
        )
    }

    @Test
    fun validar_rechazaUsarLaMismaClaveTemporal() {
        viewModel.onNuevaCambia("Kp7#mX4qR2")
        viewModel.onConfirmacionCambia("Kp7#mX4qR2")

        assertFalse(viewModel.validar())
        assertEquals(
            "La nueva contraseña debe ser distinta a la clave temporal",
            viewModel.uiState.value.errorNueva
        )
    }

    @Test
    fun validar_exigeQueLaConfirmacionCoincida() {
        viewModel.onNuevaCambia("MiClave#2026")
        viewModel.onConfirmacionCambia("MiClave#2025")

        assertFalse(viewModel.validar())
        assertNull(viewModel.uiState.value.errorNueva)
        assertEquals("Las contraseñas no coinciden", viewModel.uiState.value.errorConfirmacion)
    }

    @Test
    fun validar_aceptaUnaContrasenaSeguraYDistinta() {
        viewModel.onNuevaCambia("MiClave#2026")
        viewModel.onConfirmacionCambia("MiClave#2026")

        assertTrue(viewModel.validar())
        assertNull(viewModel.uiState.value.errorNueva)
        assertNull(viewModel.uiState.value.errorConfirmacion)
    }

    @Test
    fun guardar_conDatosInvalidosNoLlamaAlServicioNiAbreLaSesion() {
        viewModel.onNuevaCambia("corta")
        viewModel.onGuardar()

        assertNull(api.ultimoCambioContrasena)
        assertFalse(sesionGuardada)
        assertFalse(viewModel.uiState.value.cambioExitoso)
    }
}
