package com.example.appprotocolos_eq014.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appprotocolos_eq014.R
import com.example.appprotocolos_eq014.model.uistate.CambiarClaveUiState
import com.example.appprotocolos_eq014.ui.components.BarraSuperior
import com.example.appprotocolos_eq014.ui.components.BotonPrincipal
import com.example.appprotocolos_eq014.ui.components.CampoContrasena
import com.example.appprotocolos_eq014.ui.components.MensajeAvisoProtocolo
import com.example.appprotocolos_eq014.ui.components.TituloSeccion
import com.example.appprotocolos_eq014.ui.theme.AppProtocolos_EQ014Theme
import com.example.appprotocolos_eq014.viewmodel.CambiarClaveViewModel

@Composable
fun CambiarClaveScreen(
    viewModel: CambiarClaveViewModel,
    onContrasenaCambiada: () -> Unit,
    onCancelar: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.cambioExitoso) {
        if (uiState.cambioExitoso) {
            onContrasenaCambiada()
        }
    }

    BackHandler {
        if (!uiState.cargando) onCancelar()
    }

    CambiarClaveContent(
        uiState = uiState,
        onNuevaCambia = viewModel::onNuevaCambia,
        onConfirmacionCambia = viewModel::onConfirmacionCambia,
        onAlternarVisibilidad = viewModel::onAlternarVisibilidad,
        onGuardar = viewModel::onGuardar,
        onCancelar = onCancelar
    )
}

@Composable
fun CambiarClaveContent(
    uiState: CambiarClaveUiState,
    onNuevaCambia: (String) -> Unit,
    onConfirmacionCambia: (String) -> Unit,
    onAlternarVisibilidad: () -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BarraSuperior(
            titulo = stringResource(R.string.cambiar_clave_titulo),
            onVolver = { if (!uiState.cargando) onCancelar() }
        )

        if (uiState.cargando) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TituloSeccion(stringResource(R.string.cambiar_clave_subtitulo))
            Text(
                text = stringResource(R.string.cambiar_clave_detalle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.recuperar_paso_nueva),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            uiState.errorGeneral?.let { MensajeAvisoProtocolo(it) }
            CampoContrasena(
                valor = uiState.nuevaContrasena,
                onValorCambia = onNuevaCambia,
                etiqueta = stringResource(R.string.recuperar_nueva),
                visible = uiState.contrasenaVisible,
                onAlternarVisible = onAlternarVisibilidad,
                error = uiState.errorNueva,
                habilitado = !uiState.cargando
            )
            CampoContrasena(
                valor = uiState.confirmacion,
                onValorCambia = onConfirmacionCambia,
                etiqueta = stringResource(R.string.recuperar_confirmar),
                visible = uiState.contrasenaVisible,
                onAlternarVisible = onAlternarVisibilidad,
                error = uiState.errorConfirmacion,
                habilitado = !uiState.cargando
            )
            BotonPrincipal(
                texto = stringResource(R.string.btn_guardar_y_continuar),
                onClick = onGuardar,
                habilitado = !uiState.cargando,
                icono = R.drawable.ic_check,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CambiarClavePreview() {
    AppProtocolos_EQ014Theme {
        CambiarClaveContent(
            uiState = CambiarClaveUiState(errorConfirmacion = "Las contraseñas no coinciden"),
            onNuevaCambia = {},
            onConfirmacionCambia = {},
            onAlternarVisibilidad = {},
            onGuardar = {},
            onCancelar = {}
        )
    }
}
