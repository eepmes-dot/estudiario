package com.estudiario.repositorio.sqlite;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.estudiario.modelo.Asignatura;
import com.estudiario.modelo.EstadoTarea;
import com.estudiario.modelo.Prioridad;
import com.estudiario.modelo.SesionEstudio;
import com.estudiario.modelo.Tarea;
import com.estudiario.modelo.Usuario;

// Pasa cada fila SQL a un objeto Java (Usuario, Asignatura, ...).
final class Mapeos {

    private Mapeos() {
    }

    static Usuario usuario(ResultSet filas) throws SQLException {
        return new Usuario(
                filas.getLong("id"),
                filas.getString("nombre"),
                filas.getString("email"),
                LocalDateTime.parse(filas.getString("creado_en"))
        );
    }

    static Asignatura asignatura(ResultSet filas) throws SQLException {
        return new Asignatura(
                filas.getLong("id"),
                filas.getLong("usuario_id"),
                filas.getString("nombre"),
                filas.getString("color")
        );
    }

    static Tarea tarea(ResultSet filas) throws SQLException {
        return new Tarea(
                filas.getLong("id"),
                filas.getLong("asignatura_id"),
                filas.getString("titulo"),
                filas.getString("descripcion"),
                fecha(filas, "fecha_limite"),
                Prioridad.valueOf(filas.getString("prioridad")),
                EstadoTarea.valueOf(filas.getString("estado"))
        );
    }

    static SesionEstudio sesion(ResultSet filas) throws SQLException {
        return new SesionEstudio(
                filas.getLong("id"),
                filas.getLong("usuario_id"),
                filas.getLong("asignatura_id"),
                referencia(filas, "tarea_id"),
                filas.getInt("minutos"),
                LocalDate.parse(filas.getString("fecha")),
                filas.getString("notas")
        );
    }

    static void texto(PreparedStatement sentencia, int indice, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            sentencia.setNull(indice, Types.VARCHAR);
        } else {
            sentencia.setString(indice, valor);
        }
    }

    static void fecha(PreparedStatement sentencia, int indice, LocalDate fecha) throws SQLException {
        if (fecha == null) {
            sentencia.setNull(indice, Types.VARCHAR);
        } else {
            sentencia.setString(indice, fecha.toString());
        }
    }

    static void referencia(PreparedStatement sentencia, int indice, Long valor) throws SQLException {
        if (valor == null) {
            sentencia.setNull(indice, Types.INTEGER);
        } else {
            sentencia.setLong(indice, valor);
        }
    }

    private static LocalDate fecha(ResultSet filas, String columna) throws SQLException {
        String texto = filas.getString(columna);
        return texto == null ? null : LocalDate.parse(texto);
    }

    private static Long referencia(ResultSet filas, String columna) throws SQLException {
        long valor = filas.getLong(columna);
        return filas.wasNull() ? null : valor;
    }
}
