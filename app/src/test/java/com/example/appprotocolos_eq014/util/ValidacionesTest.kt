package com.example.appprotocolos_eq014.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun rutValido_aceptaDigitoCorrectoYRechazaElResto() {
        assertTrue(Validaciones.rutValido("17.284.519-3"))
        assertTrue(Validaciones.rutValido("11111111-1"))
        assertTrue(Validaciones.rutValido("15.906.334-8"))
        assertFalse(Validaciones.rutValido("17.284.519-4"))
        assertFalse(Validaciones.rutValido("1"))
        assertFalse(Validaciones.rutValido("12A45678-9"))
    }

    @Test
    fun rutValido_calculaDigitoCeroYK() {
        assertTrue(Validaciones.rutValido("10.000.013-K"))
        assertTrue(Validaciones.rutValido("6-k"))
        assertTrue(Validaciones.rutValido("10.000.004-0"))
    }

    @Test
    fun formatearRut_agregaPuntosYGuion() {
        assertEquals("17.284.519-3", Validaciones.formatearRut("172845193"))
        assertEquals("1", Validaciones.formatearRut(" 1 "))
    }

    @Test
    fun errorRut_distingueVacioEInvalido() {
        assertEquals("Ingresa el RUT", Validaciones.errorRut(" "))
        assertEquals("RUT inválido: el dígito verificador no coincide", Validaciones.errorRut("17284519-0"))
        assertNull(Validaciones.errorRut("17284519-3"))
    }

    @Test
    fun telefono_normalizaYValidaCelularChileno() {
        assertEquals("912345678", Validaciones.normalizarTelefono("+56 9 1234 5678"))
        assertTrue(Validaciones.telefonoValido("(9) 1234-5678"))
        assertFalse(Validaciones.telefonoValido("22345678"))
        assertEquals("+56 9 1234 5678", Validaciones.telefonoCompleto("912345678"))
        assertEquals("123", Validaciones.telefonoCompleto(" 123 "))
        assertEquals("Ingresa tu teléfono", Validaciones.errorTelefono(""))
        assertEquals("Teléfono inválido. Ej: 912345678", Validaciones.errorTelefono("123"))
        assertNull(Validaciones.errorTelefono("912345678"))
    }

    @Test
    fun correo_validaFormato() {
        assertTrue(Validaciones.correoValido(" nombre@empresa.cl "))
        assertEquals("Ingresa tu correo electrónico", Validaciones.errorCorreo(""))
        assertEquals("Correo inválido. Ejemplo: nombre@empresa.cl", Validaciones.errorCorreo("nombre@"))
        assertNull(Validaciones.errorCorreo("nombre@empresa.cl"))
    }

    @Test
    fun errorContrasena_explicaLoQueFalta() {
        assertEquals("Ingresa tu contraseña", Validaciones.errorContrasena(""))
        assertEquals("La contraseña no puede tener espacios", Validaciones.errorContrasena("Mi Clave#1"))
        assertEquals(
            "Debe tener al menos: 8 caracteres, una mayúscula, un número, un carácter especial",
            Validaciones.errorContrasena("abc")
        )
        assertEquals("Debe tener al menos: una minúscula", Validaciones.errorContrasena("MICLAVE#2026"))
        assertNull(Validaciones.errorContrasena("MiClave#2026"))
    }

    @Test
    fun errorNombreYObligatorio_soloFallanConTextoVacio() {
        assertEquals("El nombre es obligatorio", Validaciones.errorNombre(" "))
        assertNull(Validaciones.errorNombre("Ana"))
        assertEquals("Falta", Validaciones.errorObligatorio("", "Falta"))
        assertNull(Validaciones.errorObligatorio("x", "Falta"))
    }
}
