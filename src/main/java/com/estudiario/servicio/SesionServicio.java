package com.estudiario.servicio;

import com.estudiario.modelo.SesionEstudio;
import com.estudiario.repositorio.SesionRepositorio;

import java.time.LocalDate;
import java.util.List;

// Reglas de las sesiones de estudio. La pantalla llamará a listar y crear.
public class SesionServicio {

    private final SesionRepositorio sesiones;

    public SesionServicio(SesionRepositorio sesiones) {
        this.sesiones = sesiones;
    }

    public List<SesionEstudio> listar(long usuarioId) {
        return sesiones.listar(usuarioId);
    }

    // --- alta ---
    // minutos tiene que ser un número entre 1 y 600 (el CHECK de la tabla)
    public SesionEstudio crear(long usuarioId, long asignaturaId, String minutosTexto) {
        if (minutosTexto == null || minutosTexto.isBlank()) {
            throw new ValidacionException("Escribe los minutos");
        }

        int minutos;
        try {
            minutos = Integer.parseInt(minutosTexto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("Los minutos tienen que ser un número");
        }

        if (minutos < 1 || minutos > 600) {
            throw new ValidacionException("Los minutos tienen que estar entre 1 y 600");
        }

        return sesiones.insertar(
                usuarioId,
                asignaturaId,
                null,
                minutos,
                LocalDate.now(),
                null
        );
    }
}