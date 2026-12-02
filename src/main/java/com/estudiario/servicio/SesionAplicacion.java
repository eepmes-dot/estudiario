package com.estudiario.servicio;

import com.estudiario.modelo.Usuario;

// Quién está logueado. De momento el Usuario se pasa por parámetro; esta clase queda para más adelante.
public final class SesionAplicacion {
    private Usuario usuario;

    public void iniciar(Usuario usuario) {
        this.usuario = usuario;
    }

    public void cerrar() {
        this.usuario = null;
    }

    public boolean activa() {
        return usuario != null;
    }

    public Usuario usuario() {
        if (usuario == null) {
            throw new IllegalStateException("No hay una sesión iniciada.");
        }
        return usuario;
    }
}
