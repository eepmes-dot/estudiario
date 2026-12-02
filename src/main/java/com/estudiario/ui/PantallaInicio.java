package com.estudiario.ui;

import com.estudiario.EstudiarioApp;
import com.estudiario.modelo.Asignatura;
import com.estudiario.modelo.SesionEstudio;
import com.estudiario.modelo.Tarea;
import com.estudiario.modelo.Usuario;
import com.estudiario.servicio.AsignaturaServicio;
import com.estudiario.servicio.SesionServicio;
import com.estudiario.servicio.TareaServicio;
import com.estudiario.servicio.ValidacionException;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.animation.FadeTransition;
import javafx.util.Duration;

// Inicio: asignaturas, tareas de la seleccionada y sesiones de estudio.
public class PantallaInicio {

    private final EstudiarioApp app;
    private final Stage escenario;
    private final Usuario usuario;
    private final AsignaturaServicio asignaturas;
    private final TareaServicio tareas;
    private final SesionServicio sesiones;

    public PantallaInicio(
            EstudiarioApp app,
            Stage escenario,
            Usuario usuario,
            AsignaturaServicio asignaturas,
            TareaServicio tareas,
            SesionServicio sesiones
    ) {
        this.app = app;
        this.escenario = escenario;
        this.usuario = usuario;
        this.asignaturas = asignaturas;
        this.tareas = tareas;
        this.sesiones = sesiones;
    }

    public void mostrar() {
        Label bienvenida = new Label("Hola, " + usuario.getNombre());
        Label mensaje = new Label();

        // --- asignaturas ---
        ListView<Asignatura> listaAsignaturas = new ListView<>();
        listaAsignaturas.setPrefHeight(120);
        listaAsignaturas.getItems().addAll(asignaturas.listar(usuario.getId()));

        TextField nombreAsignatura = new TextField();
        nombreAsignatura.setPromptText("Nueva asignatura");
        Button crearAsignatura = new Button("Añadir asignatura");

        crearAsignatura.setOnAction(evento -> {
            try {
                asignaturas.crear(usuario.getId(), nombreAsignatura.getText());
                nombreAsignatura.clear();
                mensaje.setText("");
                listaAsignaturas.getItems().setAll(asignaturas.listar(usuario.getId()));
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        // --- tareas ---
        Label tituloTareas = new Label("Tareas (elige una asignatura)");
        ListView<Tarea> listaTareas = new ListView<>();
        listaTareas.setPrefHeight(120);

        TextField tituloTarea = new TextField();
        tituloTarea.setPromptText("Nueva tarea");
        Button crearTarea = new Button("Añadir tarea");

        listaAsignaturas.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionada) -> {
                    listaTareas.getItems().clear();
                    if (seleccionada == null) {
                        tituloTareas.setText("Tareas (elige una asignatura)");
                        return;
                    }
                    tituloTareas.setText("Tareas de " + seleccionada.getNombre());
                    listaTareas.getItems().addAll(
                            tareas.listar(usuario.getId(), seleccionada.getId())
                    );
                }
        );

        crearTarea.setOnAction(evento -> {
            Asignatura seleccionada = listaAsignaturas.getSelectionModel().getSelectedItem();
            if (seleccionada == null) {
                mensaje.setText("Elige una asignatura");
                return;
            }
            try {
                tareas.crear(usuario.getId(), seleccionada.getId(), tituloTarea.getText());
                tituloTarea.clear();
                mensaje.setText("");
                listaTareas.getItems().setAll(
                        tareas.listar(usuario.getId(), seleccionada.getId())
                );
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        // --- sesiones ---
        Label tituloSesiones = new Label("Sesiones de estudio");
        ListView<SesionEstudio> listaSesiones = new ListView<>();
        listaSesiones.setPrefHeight(120);
        listaSesiones.getItems().addAll(sesiones.listar(usuario.getId()));

        TextField minutos = new TextField();
        minutos.setPromptText("Minutos estudiados");
        Button crearSesion = new Button("Registrar sesión");

        crearSesion.setOnAction(evento -> {
            Asignatura seleccionada = listaAsignaturas.getSelectionModel().getSelectedItem();
            if (seleccionada == null) {
                mensaje.setText("Elige una asignatura");
                return;
            }
            try {
                sesiones.crear(usuario.getId(), seleccionada.getId(), minutos.getText());
                minutos.clear();
                mensaje.setText("");
                listaSesiones.getItems().setAll(sesiones.listar(usuario.getId()));
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        Button salir = new Button("Cerrar sesión");
        salir.setOnAction(evento -> app.mostrarLogin(escenario));

        // --- estilos (nombres del archivo estilos.css) ---
        bienvenida.getStyleClass().add("titulo");
        mensaje.getStyleClass().add("mensaje-error");
        crearAsignatura.getStyleClass().add("boton-primario");
        crearTarea.getStyleClass().add("boton-primario");
        crearSesion.getStyleClass().add("boton-primario");
        salir.getStyleClass().add("boton-secundario");

        VBox raiz = new VBox(
                8,
                bienvenida,
                listaAsignaturas,
                nombreAsignatura,
                crearAsignatura,
                tituloTareas,
                listaTareas,
                tituloTarea,
                crearTarea,
                tituloSesiones,
                listaSesiones,
                minutos,
                crearSesion,
                mensaje,
                salir
        );
        raiz.setAlignment(Pos.CENTER);
        raiz.getStyleClass().add("pantalla");

        ScrollPane scroll = new ScrollPane(raiz);
        scroll.setFitToWidth(true);

        Scene escena = new Scene(scroll, 640, 640);
        escena.getStylesheets().add(getClass().getResource("/estilos.css").toExternalForm());
        escenario.setScene(escena);

        FadeTransition fade = new FadeTransition(Duration.millis(250), raiz);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
}