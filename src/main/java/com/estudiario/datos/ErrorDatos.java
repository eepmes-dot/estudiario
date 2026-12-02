package com.estudiario.datos;

// Error al hablar con SQLite (no se pudo insertar, leer, etc.).
public class ErrorDatos extends RuntimeException {

    public ErrorDatos(String mensaje) {
        super(mensaje);
    }

    public ErrorDatos(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
