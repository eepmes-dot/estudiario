package com.estudiario.servicio;

// Error de regla de negocio (campo vacío, correo repetido, clave mal).
// La pantalla lo captura y enseña e.getMessage().
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
