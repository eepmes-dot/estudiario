package com.estudiario.servicio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// Pruebas de ValidacionLogin.comprobar
class ValidacionLoginTest {

    @Test
    void correoVacioDaError() {
        String error = ValidacionLogin.comprobar("   ", "1234");
        assertEquals("Escribe correo y contraseña", error);
    }

    @Test
    void contrasenaVaciaDaError() {
        String error = ValidacionLogin.comprobar("ana@test.com", "");
        assertEquals("Escribe correo y contraseña", error);
    }

    @Test
    void correoYContrasenaOk() {
        String error = ValidacionLogin.comprobar("ana@test.com", "1234");
        assertNull(error);
    }
}