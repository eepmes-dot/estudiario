package com.estudiario.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Atajos para INSERT / UPDATE / SELECT.
// Los ? del SQL se rellenan con PreparedStatement (más seguro que concatenar texto).
public final class Consultas {

    private Consultas() {
    }

    @FunctionalInterface
    public interface Preparador {
        void preparar(PreparedStatement sentencia) throws SQLException;
    }

    @FunctionalInterface
    public interface Fila<T> {
        T leer(ResultSet filas) throws SQLException;
    }

    // --- INSERT ---
    // Devuelve el id que ha puesto SQLite (AUTOINCREMENT).
    public static long insertar(BaseDatos baseDatos, String sql, Preparador preparador) {
        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparador.preparar(sentencia);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new ErrorDatos("La base de datos no devolvió el identificador.");
                }
                return claves.getLong(1);
            }
        } catch (SQLException e) {
            throw new ErrorDatos("No se han podido guardar los datos.", e);
        }
    }

    // --- UPDATE o DELETE ---
    public static int cambiar(BaseDatos baseDatos, String sql, Preparador preparador) {
        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            preparador.preparar(sentencia);
            return sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorDatos("No se han podido guardar los datos.", e);
        }
    }

    // --- SELECT de varias filas ---
    public static <T> List<T> listar(BaseDatos baseDatos, String sql, Preparador preparador, Fila<T> fila) {
        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            preparador.preparar(sentencia);
            try (ResultSet filas = sentencia.executeQuery()) {
                List<T> resultado = new ArrayList<>();
                while (filas.next()) {
                    resultado.add(fila.leer(filas));
                }
                return resultado;
            }
        } catch (SQLException e) {
            throw new ErrorDatos("No se han podido leer los datos.", e);
        }
    }

    // --- SELECT de como mucho una fila ---
    public static <T> Optional<T> uno(BaseDatos baseDatos, String sql, Preparador preparador, Fila<T> fila) {
        return listar(baseDatos, sql, preparador, fila).stream().findFirst();
    }

    // --- SELECT COUNT(*) u otro número ---
    public static int entero(BaseDatos baseDatos, String sql, Preparador preparador) {
        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            preparador.preparar(sentencia);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() ? filas.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new ErrorDatos("No se han podido leer los datos.", e);
        }
    }
}
