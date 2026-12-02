package com.estudiario;

import com.estudiario.datos.BaseDatos;
import com.estudiario.modelo.Usuario;
import com.estudiario.repositorio.sqlite.AsignaturaRepositorioSqlite;
import com.estudiario.repositorio.sqlite.SesionRepositorioSqlite;
import com.estudiario.repositorio.sqlite.TareaRepositorioSqlite;
import com.estudiario.repositorio.sqlite.UsuarioRepositorioSqlite;
import com.estudiario.servicio.AsignaturaServicio;
import com.estudiario.servicio.CuentasServicio;
import com.estudiario.servicio.SesionServicio;
import com.estudiario.servicio.TareaServicio;
import com.estudiario.ui.PantallaInicio;
import com.estudiario.ui.PantallaLogin;
import javafx.application.Application;
import javafx.stage.Stage;

// Arranque de la app: base de datos, servicios y cambio de pantalla.
public class EstudiarioApp extends Application {

    private BaseDatos baseDatos;
    private CuentasServicio cuentas;
    private AsignaturaServicio asignaturas;
    private TareaServicio tareas;
    private SesionServicio sesiones;

    @Override
    public void start(Stage escenario) {
        escenario.setTitle("Estudiario");

        // --- SQLite ---
        baseDatos = BaseDatos.enCarpetaPersonal();
        baseDatos.iniciar();

        // --- servicios ---
        cuentas = new CuentasServicio(new UsuarioRepositorioSqlite(baseDatos));
        asignaturas = new AsignaturaServicio(new AsignaturaRepositorioSqlite(baseDatos));
        tareas = new TareaServicio(new TareaRepositorioSqlite(baseDatos));
        sesiones = new SesionServicio(new SesionRepositorioSqlite(baseDatos));

        mostrarLogin(escenario);
        escenario.show();
    }

    // --- pantallas ---
    public void mostrarLogin(Stage escenario) {
        new PantallaLogin(this, escenario, cuentas).mostrar();
    }

    public void mostrarInicio(Stage escenario, Usuario usuario) {
        new PantallaInicio(this, escenario, usuario, asignaturas, tareas, sesiones).mostrar();
    }

    public static void main(String[] args) {
        launch();
    }
}