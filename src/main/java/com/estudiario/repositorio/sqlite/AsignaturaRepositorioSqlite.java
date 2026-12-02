package com.estudiario.repositorio.sqlite;

import java.util.List;
import java.util.Optional;

import com.estudiario.datos.BaseDatos;
import com.estudiario.datos.Consultas;
import com.estudiario.datos.ErrorDatos;
import com.estudiario.modelo.Asignatura;
import com.estudiario.repositorio.AsignaturaRepositorio;

// SQLite de la tabla asignaturas.
public final class AsignaturaRepositorioSqlite implements AsignaturaRepositorio {

    private static final String SELECT = """
            SELECT id, usuario_id, nombre, color
            FROM asignaturas
            """;

    private final BaseDatos baseDatos;

    public AsignaturaRepositorioSqlite(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    // --- INSERT ---
    @Override
    public Asignatura insertar(long usuarioId, String nombre, String color) {
        long id = Consultas.insertar(baseDatos, """
                INSERT INTO asignaturas (usuario_id, nombre, color)
                VALUES (?, ?, ?)
                """, sentencia -> {
            sentencia.setLong(1, usuarioId);
            sentencia.setString(2, nombre);
            sentencia.setString(3, color);
        });
        return buscar(usuarioId, id).orElseThrow(() -> new ErrorDatos("No se ha podido crear la asignatura."));
    }

    // --- UPDATE / DELETE (aún no hay botones en la pantalla) ---
    @Override
    public void actualizar(long usuarioId, long id, String nombre, String color) {
        int filas = Consultas.cambiar(baseDatos, """
                UPDATE asignaturas
                SET nombre = ?, color = ?
                WHERE id = ? AND usuario_id = ?
                """, sentencia -> {
            sentencia.setString(1, nombre);
            sentencia.setString(2, color);
            sentencia.setLong(3, id);
            sentencia.setLong(4, usuarioId);
        });
        if (filas == 0) {
            throw new ErrorDatos("No se ha encontrado la asignatura de esta cuenta.");
        }
    }

    @Override
    public void eliminar(long usuarioId, long id) {
        int filas = Consultas.cambiar(baseDatos, """
                DELETE FROM asignaturas
                WHERE id = ? AND usuario_id = ?
                """, sentencia -> {
            sentencia.setLong(1, id);
            sentencia.setLong(2, usuarioId);
        });
        if (filas == 0) {
            throw new ErrorDatos("No se ha encontrado la asignatura de esta cuenta.");
        }
    }

    // --- SELECT ---
    @Override
    public List<Asignatura> listarPorUsuario(long usuarioId) {
        return Consultas.listar(baseDatos, SELECT + """
                WHERE usuario_id = ?
                ORDER BY nombre
                """, sentencia -> sentencia.setLong(1, usuarioId), Mapeos::asignatura);
    }

    @Override
    public Optional<Asignatura> buscar(long usuarioId, long id) {
        return Consultas.uno(baseDatos, SELECT + """
                WHERE id = ? AND usuario_id = ?
                """, sentencia -> {
            sentencia.setLong(1, id);
            sentencia.setLong(2, usuarioId);
        }, Mapeos::asignatura);
    }

    @Override
    public int contarPorUsuario(long usuarioId) {
        return Consultas.entero(baseDatos, """
                SELECT COUNT(*)
                FROM asignaturas
                WHERE usuario_id = ?
                """, sentencia -> sentencia.setLong(1, usuarioId));
    }

    @Override
    public boolean tieneTareas(long usuarioId, long asignaturaId) {
        return Consultas.entero(baseDatos, """
                SELECT COUNT(*)
                FROM tareas t
                JOIN asignaturas a ON a.id = t.asignatura_id
                WHERE t.asignatura_id = ? AND a.usuario_id = ?
                """, sentencia -> {
            sentencia.setLong(1, asignaturaId);
            sentencia.setLong(2, usuarioId);
        }) > 0;
    }

    @Override
    public boolean tieneSesiones(long usuarioId, long asignaturaId) {
        return Consultas.entero(baseDatos, """
                SELECT COUNT(*)
                FROM sesiones s
                JOIN asignaturas a ON a.id = s.asignatura_id
                WHERE s.asignatura_id = ? AND a.usuario_id = ?
                """, sentencia -> {
            sentencia.setLong(1, asignaturaId);
            sentencia.setLong(2, usuarioId);
        }) > 0;
    }
}
