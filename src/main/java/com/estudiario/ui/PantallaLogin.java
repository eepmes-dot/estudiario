package com.estudiario.ui;

import com.estudiario.EstudiarioApp;
import com.estudiario.modelo.Usuario;
import com.estudiario.servicio.CuentasServicio;
import com.estudiario.servicio.ValidacionException;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

// Login: entrar con una cuenta o crear una nueva.
public class PantallaLogin {

    private final EstudiarioApp app;
    private final Stage escenario;
    private final CuentasServicio cuentas;

    public PantallaLogin(EstudiarioApp app, Stage escenario, CuentasServicio cuentas) {
        this.app = app;
        this.escenario = escenario;
        this.cuentas = cuentas;
    }

    public void mostrar() {
        // --- campos ---
        Label titulo = new Label("Estudiario");
        titulo.getStyleClass().add("titulo");

        TextField nombre = new TextField();
        nombre.setPromptText("Nombre (solo para registrarse)");

        TextField correo = new TextField();
        correo.setPromptText("Correo");

        PasswordField contrasena = new PasswordField();
        contrasena.setPromptText("Contraseña");

        Label mensaje = new Label();
        mensaje.getStyleClass().add("mensaje-error");

        Button entrar = new Button("Entrar");
        entrar.getStyleClass().add("boton-primario");
        Button registrarse = new Button("Registrarse");
        registrarse.getStyleClass().add("boton-secundario");

        // --- Entrar ---
        entrar.setOnAction(evento -> {
            try {
                Usuario usuario = cuentas.entrar(correo.getText(), contrasena.getText());
                app.mostrarInicio(escenario, usuario);
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        // --- Registrarse ---
        registrarse.setOnAction(evento -> {
            try {
                Usuario usuario = cuentas.registrar(
                        nombre.getText(),
                        correo.getText(),
                        contrasena.getText()
                );
                app.mostrarInicio(escenario, usuario);
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        // --- columna + estilos ---
        VBox raiz = new VBox(12, titulo, nombre, correo, contrasena, entrar, registrarse, mensaje);
        raiz.setAlignment(Pos.CENTER);
        raiz.getStyleClass().add("pantalla");

        Scene escena = new Scene(raiz, 640, 420);
        escena.getStylesheets().add(getClass().getResource("/estilos.css").toExternalForm());
        escenario.setScene(escena);

        // al abrir, el contenido aparece suave (el guion pide transiciones)
        FadeTransition fade = new FadeTransition(Duration.millis(250), raiz);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
}