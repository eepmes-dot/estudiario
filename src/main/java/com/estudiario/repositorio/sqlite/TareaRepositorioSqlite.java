package com.estudiario.repositorio.sqlite;

import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.estudiario.datos.BaseDatos;
import com.estudiario.datos.Consultas;
import com.estudiario.datos.ErrorDatos;
import com.estudiario.modelo.EstadoTarea;
import com.estudiario.modelo.Prioridad;
import com.estudiario.modelo.Tarea;
import com.estudiario.repositorio.TareaRepositorio;

// SQLite de tareas. Aún no se usa en la interfaz.
public final class TareaRepositorioSqlite implements TareaRepositorio {
    private static final String SELECT = """
            SELECT t.id, t.asignatura_id, t.titulo, t.descripcion, t.fecha_limite, t.prioridad, t.estado
            FROM tareas t
            JOIN asignaturas a ON a.id = t.asignatura_id
            """;

    private final BaseDatos baseDatos;

    public TareaRepositorioSqlite(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    @Override
    public Tarea insertar(long usuarioId, long asignaturaId, String titulo, String descripcion,
                          LocalDate fechaLimite, Prioridad prioridad, EstadoTarea estado) {
        long id = Consultas.insertar(baseDatos, """
                INSERT INTO tareas (asignatura_id, titulo, descripcion, fecha_limite, prioridad, estado)
                VALUES (?, ?, ?, ?, ?, ?)
                """, sentencia -> {
            sentencia.setLong(1, asignaturaId);
            sentencia.setString(2, titulo);
            Mapeos.texto(sentencia, 3, descripcion);
            Mapeos.fecha(sentencia, 4, fechaLimite);
            sentencia.setString(5, prioridad.name());
            sentencia.setString(6, estado.name());
        });
        return buscar(usuarioId, id).orElseThrow(() -> new ErrorDatos("No se ha podido crear la tarea."));
    }

    @Override
    public void actualizar(long usuarioId, long id, String titulo, String descripcion,
                           LocalDate fechaLimite, Prioridad prioridad, EstadoTarea estado) {
        int filas = Consultas.cambiar(baseDatos, """
                UPDATE tareas
                SET titulo = ?, descripcion = ?, fecha_limite = ?, prioridad = ?, estado = ?
                WHERE id = ?
                AND asignatura_id IN (SELECT id FROM asignaturas WHERE usuario_id = ?)
                """, sentencia -> {
            sentencia.setString(1, titulo);
            Mapeos.texto(sentencia, 2, descripcion);
            Mapeos.fecha(sentencia, 3, fechaLimite);
            sentencia.setString(4, prioridad.name());
            sentencia.setString(5, estado.name());
            sentencia.setLong(6, id);
            sentencia.setLong(7, usuarioId);
        });
        if (filas == 0) {
            throw new ErrorDatos("No se ha encontrado la tarea de esta cuenta.");
        }
    }

    @Override
    public void eliminar(long usuarioId, long id) {
        int filas = Consultas.cambiar(baseDatos, """
                DELETE FROM tareas
                WHERE id = ?
                AND asignatura_id IN (SELECT id FROM asignaturas WHERE usuario_id = ?)
                """, sentencia -> {
            sentencia.setLong(1, id);
            sentencia.setLong(2, usuarioId);
        });
        if (filas == 0) {
            throw new ErrorDatos("No se ha encontrado la tarea de esta cuenta.");
        }
    }

    @Override
    public List<Tarea> listar(long usuarioId, Long asignaturaId) {
        return Consultas.listar(baseDatos, SELECT + """
                WHERE a.usuario_id = ?
                AND (? IS NULL OR t.asignatura_id = ?)
                ORDER BY t.fecha_limite IS NULL, t.fecha_limite, t.titulo
                """, sentencia -> {
            sentencia.setLong(1, usuarioId);
            if (asignaturaId == null) {
                sentencia.setNull(2, Types.INTEGER);
                sentencia.setNull(3, Types.INTEGER);
            } else {
                sentencia.setLong(2, asignaturaId);
                sentencia.setLong(3, asignaturaId);
            }
        }, Mapeos::tarea);
    }

    @Override
    public List<Tarea> listarAbiertas(long usuarioId, int limite) {
        return Consultas.listar(baseDatos, SELECT + """
                WHERE a.usuario_id = ?
                AND t.estado <> 'HECHA'
                ORDER BY t.fecha_limite IS NULL, t.fecha_limite, t.titulo
                LIMIT ?
                """, sentencia -> {
            sentencia.setLong(1, usuarioId);
            sentencia.setInt(2, limite);
        }, Mapeos::tarea);
    }

    @Override
    public Optional<Tarea> buscar(long usuarioId, long id) {
        return Consultas.uno(baseDatos, SELECT + """
                WHERE t.id = ? AND a.usuario_id = ?
                """, sentencia -> {
            sentencia.setLong(1, id);
            sentencia.setLong(2, usuarioId);
        }, Mapeos::tarea);
    }

    @Override
    public int contarAbiertas(long usuarioId) {
        return Consultas.entero(baseDatos, """
                SELECT COUNT(*)
                FROM tareas t
                JOIN asignaturas a ON a.id = t.asignatura_id
                WHERE a.usuario_id = ? AND t.estado <> 'HECHA'
                """, sentencia -> sentencia.setLong(1, usuarioId));
    }

    @Override
    public boolean tieneSesiones(long tareaId, long usuarioId) {
        return Consultas.entero(baseDatos, """
                SELECT COUNT(*)
                FROM sesiones
                WHERE tarea_id = ? AND usuario_id = ?
                """, sentencia -> {
            sentencia.setLong(1, tareaId);
            sentencia.setLong(2, usuarioId);
        }) > 0;
    }
}
