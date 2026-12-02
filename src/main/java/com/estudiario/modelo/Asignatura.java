package com.estudiario.modelo;

import java.util.Objects;

// Una fila de la tabla asignaturas. usuarioId dice de quién es.
public final class Asignatura {

    private final long id;
    private final long usuarioId;
    private final String nombre;
    private final String color;

    public Asignatura(long id, long usuarioId, String nombre, String color) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.color = color;
    }

    public long getId() {
        return id;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getColor() {
        return color;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof Asignatura asignatura && id == asignatura.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // ListView usa esto para mostrar el texto de cada fila
    @Override
    public String toString() {
        return nombre;
    }
}
