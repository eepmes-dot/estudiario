package com.estudiario.modelo;

import java.time.LocalDateTime;

// Una fila de la tabla usuarios. No lleva la contraseña: esa va hasheada en el .db.
public final class Usuario {

    private final long id;
    private final String nombre;
    private final String email;
    private final LocalDateTime creadoEn;

    public Usuario(long id, String nombre, String email, LocalDateTime creadoEn) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.creadoEn = creadoEn;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }
}
