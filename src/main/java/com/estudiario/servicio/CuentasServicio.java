package com.estudiario.servicio;

import com.estudiario.modelo.Usuario;
import com.estudiario.repositorio.UsuarioRepositorio;
import com.estudiario.seguridad.HashContrasena;

// Reglas de las cuentas. No pinta pantallas; solo valida y habla con la tabla usuarios.
public class CuentasServicio {

    private final UsuarioRepositorio usuarios;

    public CuentasServicio(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    public Usuario registrar(String nombre, String correo, String contrasena) {
        // --- campos obligatorios ---
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("Escribe el nombre");
        }

        String error = ValidacionLogin.comprobar(correo, contrasena);
        if (error != null) {
            throw new ValidacionException(error);
        }

        // --- el correo no puede estar ya usado ---
        if (usuarios.buscarPorEmail(correo.trim()).isPresent()) {
            throw new ValidacionException("Ese correo ya está registrado");
        }

        // --- guardar (la contraseña se guarda hasheada) ---
        String hash = HashContrasena.generar(contrasena);
        return usuarios.insertar(nombre.trim(), correo.trim(), hash);
    }

    public Usuario entrar(String correo, String contrasena) {
        // --- que no vayan vacíos ---
        String error = ValidacionLogin.comprobar(correo, contrasena);
        if (error != null) {
            throw new ValidacionException(error);
        }

        // --- mismo mensaje si el correo no existe o la clave falla ---
        // así no se adivina qué cuentas hay
        if (!usuarios.contrasenaCorrecta(correo.trim(), contrasena)) {
            throw new ValidacionException("Correo o contraseña incorrectos");
        }

        return usuarios.buscarPorEmail(correo.trim()).orElseThrow();
    }
}