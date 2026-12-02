package com.estudiario.servicio;

import com.estudiario.datos.ErrorDatos;
import com.estudiario.modelo.Asignatura;
import com.estudiario.modelo.ColorAsignatura;
import com.estudiario.repositorio.AsignaturaRepositorio;

import java.util.List;

// Reglas de las asignaturas. La pantalla solo llamará a listar y crear.
public class AsignaturaServicio {

    private final AsignaturaRepositorio asignaturas;

    public AsignaturaServicio(AsignaturaRepositorio asignaturas) {
        this.asignaturas = asignaturas;
    }

    // --- las del usuario que ha entrado ---
    public List<Asignatura> listar(long usuarioId) {
        return asignaturas.listarPorUsuario(usuarioId);
    }

    // --- alta ---
    public Asignatura crear(long usuarioId, String nombre) {
        // --- nombre obligatorio ---
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("Escribe el nombre de la asignatura");
        }

        // de momento el color lo ponemos fijo; luego se podrá elegir
        String color = ColorAsignatura.disponibles().get(0).getHex();

        try {
            return asignaturas.insertar(usuarioId, nombre.trim(), color);
        } catch (ErrorDatos e) {
            throw new ValidacionException("Ya tienes una asignatura con ese nombre");
        }
    }

    // no se borra si todavía tiene tareas o sesiones (integridad de las tablas)
    public void eliminar(long usuarioId, long id) {
        if (asignaturas.tieneTareas(usuarioId, id) || asignaturas.tieneSesiones(usuarioId, id)) {
            throw new ValidacionException("Borra primero las tareas y las sesiones de esta asignatura");
        }
        asignaturas.eliminar(usuarioId, id);
    }
}