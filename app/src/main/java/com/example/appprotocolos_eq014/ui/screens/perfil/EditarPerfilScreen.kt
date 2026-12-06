package com.example.appprotocolos_eq014.ui.screens.perfil

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appprotocolos_eq014.R
import com.example.appprotocolos_eq014.model.uistate.EditarPerfilUiState
import com.example.appprotocolos_eq014.model.uistate.PreguntasSeguridad
import com.example.appprotocolos_eq014.ui.components.BarraSuperior
import com.example.appprotocolos_eq014.ui.components.BotonPrincipal
import com.example.appprotocolos_eq014.ui.components.BotonSecundario
import com.example.appprotocolos_eq014.ui.components.CampoBloqueado
import com.example.appprotocolos_eq014.ui.components.CampoContrasena
import com.example.appprotocolos_eq014.ui.components.CampoTexto
import com.example.appprotocolos_eq014.ui.components.MensajeAvisoProtocolo
import com.example.appprotocolos_eq014.ui.components.SelectorDesplegable
import com.example.appprotocolos_eq014.ui.components.TarjetaSeccion
import com.example.appprotocolos_eq014.ui.theme.AppProtocolos_EQ014Theme
import com.example.appprotocolos_eq014.viewmodel.EditarPerfilViewModel

@Composable
fun EditarPerfilScreen(
    viewModel: EditarPerfilViewModel,
    onVolver: () -> Unit,
    onGuardado: () -> Unit,
    irASeguridad: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.guardadoExitoso) {
        if (uiState.guardadoExitoso) {
            onGuardado()
        }
    }

    EditarPerfilContent(
        uiState = uiState,
        onNombreCambia = viewModel::onNombreCambia,
        onRutCambia = viewModel::onRutCambia,
        onCargoCambia = viewModel::onCargoCambia,
        onTelefonoCambia = viewModel::onTelefonoCambia,
        onGuardar = viewModel::onGuardar,
        onVolver = onVolver,
        onPreguntaCambia = viewModel::onPreguntaSeguridadCambia,
        onRespuestaCambia = viewModel::onRespuestaSeguridadCambia,
        onAlternarRespuesta = viewModel::onAlternarRespuesta,
        onContrasenaActualCambia = viewModel::onContrasenaActualCambia,
        onAlternarContrasenaActual = viewModel::onAlternarContrasenaActual,
        onGuardarPregunta = viewModel::onGuardarPregunta,
        irASeguridad = irASeguridad
    )
}

@Composable
fun EditarPerfilContent(
    uiState: EditarPerfilUiState,
    onNombreCambia: (String) -> Unit,
    onRutCambia: (String) -> Unit,
    onCargoCambia: (String) -> Unit,
    onTelefonoCambia: (String) -> Unit,
    onGuardar: () -> Unit,
    onVolver: () -> Unit,
    onPreguntaCambia: (String) -> Unit = {},
    onRespuestaCambia: (String) -> Unit = {},
    onAlternarRespuesta: () -> Unit = {},
    onContrasenaActualCambia: (String) -> Unit = {},
    onAlternarContrasenaActual: () -> Unit = {},
    onGuardarPregunta: () -> Unit = {},
    irASeguridad: Boolean = false
) {
    val ayudaJefe = stringResource(R.string.ayuda_solo_jefe)
    val scrollState = rememberScrollState()

    // Al llegar desde el aviso del inicio, baja hasta la sección de la pregunta de seguridad (la última del formulario).
    LaunchedEffect(irASeguridad, uiState.isLoading) {
        if (irASeguridad && !uiState.isLoading) {
            withFrameNanos { }  // espera a que el formulario se dibuje para conocer su alto
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BarraSuperior(titulo = stringResource(R.string.perfil_editar), onVolver = onVolver)

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CampoTexto(
                valor = uiState.nombre,
                onValorCambia = onNombreCambia,
                etiqueta = stringResource(R.string.campo_nombre_completo),
                icono = R.drawable.ic_persona,
                error = uiState.errorNombre
            )

            if (uiState.puedeEditarDatosProtegidos) {
                CampoTexto(
                    valor = uiState.rut,
                    onValorCambia = onRutCambia,
                    etiqueta = stringResource(R.string.campo_rut),
                    icono = R.drawable.ic_persona,
                    error = uiState.errorRut
                )
            } else {
                CampoBloqueado(
                    etiqueta = stringResource(R.string.campo_rut_bloqueado),
                    valor = uiState.rut,
                    ayuda = ayudaJefe
                )
            }

            if (uiState.esCliente) {
                CampoBloqueado(
                    etiqueta = stringResource(R.string.campo_empresa),
                    valor = uiState.empresa,
                    ayuda = ayudaJefe
                )
                if (uiState.puedeEditarDatosProtegidos) {
                    CampoTexto(
                        valor = uiState.cargo,
                        onValorCambia = onCargoCambia,
                        etiqueta = stringResource(R.string.campo_cargo),
                        icono = R.drawable.ic_persona,
                        error = uiState.errorCargo
                    )
                } else {
                    CampoBloqueado(
                        etiqueta = stringResource(R.string.campo_cargo_bloqueado),
                        valor = uiState.cargo,
                        ayuda = ayudaJefe
                    )
                }
            } else {
                CampoBloqueado(
                    etiqueta = stringResource(R.string.campo_perfil),
                    valor = uiState.rol,
                    ayuda = stringResource(R.string.ayuda_perfil_dominio)
                )
            }

            CampoTexto(
                valor = uiState.telefono,
                onValorCambia = onTelefonoCambia,
                etiqueta = stringResource(R.string.campo_telefono),
                icono = R.drawable.ic_telefono,
                error = uiState.errorTelefono,
                tipoTeclado = KeyboardType.Phone
            )

            CampoBloqueado(
                etiqueta = stringResource(R.string.campo_correo),
                valor = uiState.correo,
                ayuda = stringResource(R.string.ayuda_correo_fijo)
            )

            AnimatedVisibility(
                visible = uiState.errorGeneral != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = uiState.errorGeneral.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            BotonPrincipal(
                texto = stringResource(R.string.btn_guardar_cambios),
                onClick = onGuardar,
                habilitado = !uiState.guardando,
                icono = R.drawable.ic_check,
                modifier = Modifier.fillMaxWidth()
            )

            BotonSecundario(
                texto = stringResource(R.string.dialogo_cancelar),
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth()
            )

            TarjetaSeccion(titulo = stringResource(R.string.registro_seguridad)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = uiState.preguntaActual
                            ?.let { stringResource(R.string.perfil_seguridad_actual, it) }
                            ?: stringResource(R.string.perfil_seguridad_sin),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SelectorDesplegable(
                        etiqueta = stringResource(R.string.registro_pregunta),
                        opciones = PreguntasSeguridad.lista,
                        seleccion = uiState.preguntaNueva,
                        textoDe = { it },
                        onSeleccion = onPreguntaCambia,
                        error = uiState.errorPregunta,
                        habilitado = !uiState.guardandoPregunta
                    )
                    CampoContrasena(
                        valor = uiState.respuestaSeguridad,
                        onValorCambia = onRespuestaCambia,
                        etiqueta = stringResource(R.string.registro_respuesta),
                        visible = uiState.respuestaVisible,
                        onAlternarVisible = onAlternarRespuesta,
                        error = uiState.errorRespuesta,
                        habilitado = !uiState.guardandoPregunta,
                        descripcionVisibilidad = stringResource(
                            if (uiState.respuestaVisible) R.string.registro_ocultar_respuesta
                            else R.string.registro_mostrar_respuesta
                        )
                    )
                    Text(
                        text = stringResource(R.string.perfil_seguridad_ayuda),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CampoContrasena(
                        valor = uiState.contrasenaActual,
                        onValorCambia = onContrasenaActualCambia,
                        etiqueta = stringResource(R.string.perfil_contrasena_actual),
                        visible = uiState.contrasenaVisible,
                        onAlternarVisible = onAlternarContrasenaActual,
                        error = uiState.errorContrasenaActual,
                        habilitado = !uiState.guardandoPregunta
                    )
                    uiState.errorSeguridad?.let { MensajeAvisoProtocolo(it) }
                    uiState.mensajeSeguridad?.let { MensajeAvisoProtocolo(it, esError = false) }
                    BotonPrincipal(
                        texto = stringResource(R.string.btn_guardar_pregunta),
                        onClick = onGuardarPregunta,
                        habilitado = !uiState.guardandoPregunta,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EditarPerfilPreview() {
    AppProtocolos_EQ014Theme {
        EditarPerfilContent(
            uiState = EditarPerfilUiState(
                isLoading = false,
                nombre = "Matías Godoy Herrera",
                rut = "17.284.519-3",
                rol = "Técnico de terreno",
                telefono = "+56 9 8123",
                correo = "mgodoy@induztek.ejemplo",
                errorTelefono = "Ingresa un celular válido. Ejemplo: 912345678"
            ),
            onNombreCambia = {},
            onRutCambia = {},
            onCargoCambia = {},
            onTelefonoCambia = {},
            onGuardar = {},
            onVolver = {}
        )
    }
}
