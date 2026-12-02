package com.estudiario.servicio;

import com.estudiario.modelo.EstadoTarea;
import com.estudiario.modelo.Prioridad;
import com.estudiario.modelo.Tarea;
import com.estudiario.repositorio.TareaRepositorio;

import java.util.List;

// Reglas de las tareas. La pantalla llamará a listar y crear.
public class TareaServicio {

    private final TareaRepositorio tareas;

    public TareaServicio(TareaRepositorio tareas) {
        this.tareas = tareas;
    }

    // --- las de una asignatura ---
    public List<Tarea> listar(long usuarioId, long asignaturaId) {
        return tareas.listar(usuarioId, asignaturaId);
    }

    // --- alta ---
    // de momento solo pedimos el título; prioridad media y estado pendiente
    public Tarea crear(long usuarioId, long asignaturaId, String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ValidacionException("Escribe el título de la tarea");
        }

        return tareas.insertar(
                usuarioId,
                asignaturaId,
                titulo.trim(),
                null,
                null,
                Prioridad.MEDIA,
                EstadoTarea.PENDIENTE
        );
    }

    public void eliminar(long usuarioId, long id) {
        try {
            tareas.eliminar(usuarioId, id);
        } catch (RuntimeException e) {
            throw new ValidacionException("No se ha podido borrar la tarea");
        }
    }
}