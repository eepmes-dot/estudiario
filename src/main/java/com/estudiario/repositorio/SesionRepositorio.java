package com.estudiario.repositorio;

import com.estudiario.modelo.SesionEstudio;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Operaciones de la tabla sesiones. Aún no hay pantalla.
public interface SesionRepositorio {
    SesionEstudio insertar(long usuarioId, long asignaturaId, Long tareaId,
                           int minutos, LocalDate fecha, String notas);

    void eliminar(long usuarioId, long id);

    List<SesionEstudio> listar(long usuarioId);

    Optional<SesionEstudio> buscar(long usuarioId, long id);

    int minutosEntre(long usuarioId, LocalDate desde, LocalDate hasta);
}
