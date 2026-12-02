package com.estudiario.servicio;

// Error de regla (parecida a ValidacionException). La usaremos si hace falta más adelante.
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
