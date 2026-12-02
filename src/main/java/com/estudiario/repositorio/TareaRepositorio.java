package com.estudiario.repositorio;

import com.estudiario.modelo.EstadoTarea;
import com.estudiario.modelo.Prioridad;
import com.estudiario.modelo.Tarea;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Operaciones de la tabla tareas. Aún no hay pantalla.
public interface TareaRepositorio {
    Tarea insertar(long usuarioId, long asignaturaId, String titulo, String descripcion,
                   LocalDate fechaLimite, Prioridad prioridad, EstadoTarea estado);

    void actualizar(long usuarioId, long id, String titulo, String descripcion,
                    LocalDate fechaLimite, Prioridad prioridad, EstadoTarea estado);

    void eliminar(long usuarioId, long id);

    List<Tarea> listar(long usuarioId, Long asignaturaId);

    List<Tarea> listarAbiertas(long usuarioId, int limite);

    Optional<Tarea> buscar(long usuarioId, long id);

    int contarAbiertas(long usuarioId);

    boolean tieneSesiones(long tareaId, long usuarioId);
}
