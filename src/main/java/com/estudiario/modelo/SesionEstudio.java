package com.estudiario.modelo;

import java.time.LocalDate;

// Fila de la tabla sesiones. Aún no hay pantalla; se usará después.
public final class SesionEstudio {
    private final long id;
    private final long usuarioId;
    private final long asignaturaId;
    private final Long tareaId;
    private final int minutos;
    private final LocalDate fecha;
    private final String notas;

    public SesionEstudio(long id, long usuarioId, long asignaturaId, Long tareaId,
                         int minutos, LocalDate fecha, String notas) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.asignaturaId = asignaturaId;
        this.tareaId = tareaId;
        this.minutos = minutos;
        this.fecha = fecha;
        this.notas = notas;
    }

    public long getId() {
        return id;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public long getAsignaturaId() {
        return asignaturaId;
    }

    public Long getTareaId() {
        return tareaId;
    }

    public int getMinutos() {
        return minutos;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getNotas() {
        return notas;
    }

    // ListView muestra esto en cada fila
    @Override
    public String toString() {
        return minutos + " min — " + fecha;
    }
}
