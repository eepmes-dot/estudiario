package com.estudiario.repositorio.sqlite;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.estudiario.datos.BaseDatos;
import com.estudiario.datos.Consultas;
import com.estudiario.datos.ErrorDatos;
import com.estudiario.modelo.SesionEstudio;
import com.estudiario.repositorio.SesionRepositorio;

// SQLite de sesiones de estudio. Aún no se usa en la interfaz.
public final class SesionRepositorioSqlite implements SesionRepositorio {
    private static final String SELECT = """
            SELECT id, usuario_id, asignatura_id, tarea_id, minutos, fecha, notas
            FROM sesiones
            """;

    private final BaseDatos baseDatos;

    public SesionRepositorioSqlite(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    @Override
    public SesionEstudio insertar(long usuarioId, long asignaturaId, Long tareaId,
                                  int minutos, LocalDate fecha, String notas) {
        long id = Consultas.insertar(baseDatos, """
                INSERT INTO sesiones (usuario_id, asignatura_id, tarea_id, minutos, fecha, notas)
                VALUES (?, ?, ?, ?, ?, ?)
                """, sentencia -> {
            sentencia.setLong(1, usuarioId);
            sentencia.setLong(2, asignaturaId);
            Mapeos.referencia(sentencia, 3, tareaId);
            sentencia.setInt(4, minutos);
            sentencia.setString(5, fecha.toString());
            Mapeos.texto(sentencia, 6, notas);
        });
        return buscar(usuarioId, id).orElseThrow(() -> new ErrorDatos("No se ha podido registrar la sesión."));
    }

    @Override
    public void eliminar(long usuarioId, long id) {
        int filas = Consultas.cambiar(baseDatos, """
                DELETE FROM sesiones
                WHERE id = ? AND usuario_id = ?
                """, sentencia -> {
            sentencia.setLong(1, id);
            sentencia.setLong(2, usuarioId);
        });
        if (filas == 0) {
            throw new ErrorDatos("No se ha encontrado la sesión de esta cuenta.");
        }
    }

    @Override
    public List<SesionEstudio> listar(long usuarioId) {
        return Consultas.listar(baseDatos, SELECT + """
                WHERE usuario_id = ?
                ORDER BY fecha DESC, id DESC
                """, sentencia -> sentencia.setLong(1, usuarioId), Mapeos::sesion);
    }

    @Override
    public Optional<SesionEstudio> buscar(long usuarioId, long id) {
        return Consultas.uno(baseDatos, SELECT + """
                WHERE id = ? AND usuario_id = ?
                """, sentencia -> {
            sentencia.setLong(1, id);
            sentencia.setLong(2, usuarioId);
        }, Mapeos::sesion);
    }

    @Override
    public int minutosEntre(long usuarioId, LocalDate desde, LocalDate hasta) {
        return Consultas.entero(baseDatos, """
                SELECT COALESCE(SUM(minutos), 0)
                FROM sesiones
                WHERE usuario_id = ? AND fecha >= ? AND fecha <= ?
                """, sentencia -> {
            sentencia.setLong(1, usuarioId);
            sentencia.setString(2, desde.toString());
            sentencia.setString(3, hasta.toString());
        });
    }
}
