package com.estudiario.datos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Conexión con el archivo SQLite (estudiario.db).
public final class BaseDatos {

    private final String url;
    private final Path archivo;

    // --- dónde se guarda ---
    // En Windows: C:\Users\<tu usuario>\.estudiario\estudiario.db
    public static BaseDatos enCarpetaPersonal() {
        Path archivo = Path.of(System.getProperty("user.home"), ".estudiario", "estudiario.db");
        return new BaseDatos(archivo);
    }

    // Para pruebas: un .db temporal que se borra al cerrar Java
    public static BaseDatos enArchivoTemporal() {
        try {
            Path archivo = Files.createTempFile("estudiario-", ".db");
            archivo.toFile().deleteOnExit();
            return new BaseDatos(archivo);
        } catch (IOException e) {
            throw new ErrorDatos("No se ha podido crear la base de datos de prueba.", e);
        }
    }

    public BaseDatos(Path archivo) {
        this.archivo = archivo.toAbsolutePath();
        this.url = "jdbc:sqlite:" + this.archivo;
    }

    // --- primera vez (y las siguientes) ---
    // Crea la carpeta, lee esquema.sql y ejecuta los CREATE TABLE.
    public void iniciar() {
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            try (var recurso = BaseDatos.class.getResourceAsStream("/esquema.sql")) {
                if (recurso == null) {
                    throw new ErrorDatos("No se ha encontrado el esquema de la base de datos.");
                }
                String script = new String(recurso.readAllBytes(), StandardCharsets.UTF_8);
                try (Connection conexion = conectar(); Statement sentencia = conexion.createStatement()) {
                    for (String sql : script.split(";")) {
                        if (!sql.isBlank()) {
                            sentencia.execute(sql);
                        }
                    }
                }
            }
        } catch (IOException | SQLException e) {
            throw new ErrorDatos("No se ha podido preparar la base de datos.", e);
        }
    }

    // --- cada consulta ---
    public Connection conectar() throws SQLException {
        Connection conexion = DriverManager.getConnection(url);
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        }
        return conexion;
    }
}
