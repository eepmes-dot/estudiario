package com.estudiario.servicio;

// Comprueba que correo y contraseña no vengan vacíos.
// Devuelve el texto del error, o null si está bien (null = no hay error).
public class ValidacionLogin {

    public static String comprobar(String correo, String contrasena) {
        // --- correo ---
        if (correo == null || correo.isBlank()) {
            return "Escribe correo y contraseña";
        }

        // --- contraseña ---
        if (contrasena == null || contrasena.isEmpty()) {
            return "Escribe correo y contraseña";
        }

        return null;
    }
}
