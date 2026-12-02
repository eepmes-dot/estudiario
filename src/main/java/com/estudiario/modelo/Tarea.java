package com.estudiario.modelo;

import java.time.LocalDate;
import java.util.Objects;

// Fila de la tabla tareas. Aún no hay pantalla; se usará después.
public final class Tarea {
    private final long id;
    private final long asignaturaId;
    private final String titulo;
    private final String descripcion;
    private final LocalDate fechaLimite;
    private final Prioridad prioridad;
    private final EstadoTarea estado;

    public Tarea(long id, long asignaturaId, String titulo, String descripcion,
                 LocalDate fechaLimite, Prioridad prioridad, EstadoTarea estado) {
        this.id = id;
        this.asignaturaId = asignaturaId;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaLimite = fechaLimite;
        this.prioridad = prioridad;
        this.estado = estado;
    }

    public long getId() {
        return id;
    }

    public long getAsignaturaId() {
        return asignaturaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public EstadoTarea getEstado() {
        return estado;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof Tarea tarea && id == tarea.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return titulo;
    }
}
