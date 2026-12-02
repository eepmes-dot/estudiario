package com.estudiario.repositorio;

import com.estudiario.modelo.Asignatura;

import java.util.List;
import java.util.Optional;

// Operaciones sobre la tabla asignaturas.
public interface AsignaturaRepositorio {

    Asignatura insertar(long usuarioId, String nombre, String color);

    void actualizar(long usuarioId, long id, String nombre, String color);

    void eliminar(long usuarioId, long id);

    List<Asignatura> listarPorUsuario(long usuarioId);

    Optional<Asignatura> buscar(long usuarioId, long id);

    int contarPorUsuario(long usuarioId);

    boolean tieneTareas(long usuarioId, long asignaturaId);

    boolean tieneSesiones(long usuarioId, long asignaturaId);
}
