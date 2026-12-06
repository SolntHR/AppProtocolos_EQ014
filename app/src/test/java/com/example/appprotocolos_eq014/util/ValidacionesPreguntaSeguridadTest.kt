package com.example.appprotocolos_eq014.util

import com.example.appprotocolos_eq014.model.uistate.PreguntasSeguridad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesPreguntaSeguridadTest {

    @Test
    fun sinPreguntaRespuestaNiContrasenaMarcaLosTresCampos() {
        val errores = ValidacionesPreguntaSeguridad.validar(null, "  ", "")

        assertTrue(errores.hayErrores)
        assertEquals("Selecciona una pregunta de seguridad", errores.pregunta)
        assertEquals("Ingresa tu respuesta de seguridad", errores.respuesta)
        assertEquals("Ingresa tu contraseña actual para confirmar", errores.contrasena)
    }

    @Test
    fun preguntaDeLaListaConRespuestaYContrasenaEsValida() {
        val errores = ValidacionesPreguntaSeguridad.validar(
            PreguntasSeguridad.lista.first(),
            "Firulais",
            "Induztek#2026"
        )

        assertFalse(errores.hayErrores)
    }
}
