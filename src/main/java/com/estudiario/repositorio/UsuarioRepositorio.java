package com.estudiario.repositorio;

import com.estudiario.modelo.Usuario;

import java.util.Optional;

// Operaciones sobre la tabla usuarios.
// La interfaz no sabe si detrás hay SQLite u otra cosa.
public interface UsuarioRepositorio {

    Usuario insertar(String nombre, String email, String hashContrasena);

    Optional<Usuario> buscarPorEmail(String email);

    Optional<Usuario> buscarPorId(long id);

    boolean contrasenaCorrecta(String email, String contrasena);
}
