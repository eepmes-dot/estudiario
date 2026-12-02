package com.estudiario.repositorio.sqlite;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import com.estudiario.datos.BaseDatos;
import com.estudiario.datos.Consultas;
import com.estudiario.datos.ErrorDatos;
import com.estudiario.modelo.Usuario;
import com.estudiario.repositorio.UsuarioRepositorio;
import com.estudiario.seguridad.HashContrasena;

// Implementación SQLite de UsuarioRepositorio.
public final class UsuarioRepositorioSqlite implements UsuarioRepositorio {

    private final BaseDatos baseDatos;

    public UsuarioRepositorioSqlite(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    // --- INSERT ---
    @Override
    public Usuario insertar(String nombre, String email, String hashContrasena) {
        long id = Consultas.insertar(baseDatos, """
                INSERT INTO usuarios (nombre, email, hash_contrasena, creado_en)
                VALUES (?, ?, ?, ?)
                """, sentencia -> {
            sentencia.setString(1, nombre);
            sentencia.setString(2, email);
            sentencia.setString(3, hashContrasena);
            sentencia.setString(4, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        });
        return buscarPorId(id).orElseThrow(() -> new ErrorDatos("No se ha podido crear la cuenta."));
    }

    // --- SELECT por correo ---
    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return Consultas.uno(baseDatos, """
                SELECT id, nombre, email, creado_en
                FROM usuarios
                WHERE email = ?
                """, sentencia -> sentencia.setString(1, email), Mapeos::usuario);
    }

    // --- SELECT por id ---
    @Override
    public Optional<Usuario> buscarPorId(long id) {
        return Consultas.uno(baseDatos, """
                SELECT id, nombre, email, creado_en
                FROM usuarios
                WHERE id = ?
                """, sentencia -> sentencia.setLong(1, id), Mapeos::usuario);
    }

    // --- login ---
    @Override
    public boolean contrasenaCorrecta(String email, String contrasena) {
        Optional<String> hash = Consultas.uno(baseDatos, """
                SELECT hash_contrasena
                FROM usuarios
                WHERE email = ?
                """, sentencia -> sentencia.setString(1, email), filas -> filas.getString(1));
        if (hash.isEmpty()) {
            HashContrasena.consumirMismoTiempo(contrasena);
            return false;
        }
        return HashContrasena.verificar(contrasena, hash.get());
    }
}
