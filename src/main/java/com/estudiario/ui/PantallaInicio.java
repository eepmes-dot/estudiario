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
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

// Inicio: tres columnas (asignaturas, tareas, sesiones).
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
        Button salir = new Button("Cerrar sesión");
        salir.setOnAction(evento -> app.mostrarLogin(escenario));

        // --- asignaturas ---
        Label tituloAsignaturas = new Label("Asignaturas");
        ListView<Asignatura> listaAsignaturas = new ListView<>();
        listaAsignaturas.setPlaceholder(new Label("No hay asignaturas"));
        listaAsignaturas.getItems().addAll(asignaturas.listar(usuario.getId()));

        TextField nombreAsignatura = new TextField();
        nombreAsignatura.setPromptText("Nueva asignatura");
        Button crearAsignatura = new Button("Añadir");
        Button borrarAsignatura = new Button("Eliminar");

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
        Label tituloTareas = new Label("Tareas");
        Label huecoTareas = new Label("Elige una asignatura");
        ListView<Tarea> listaTareas = new ListView<>();
        listaTareas.setPlaceholder(huecoTareas);

        TextField tituloTarea = new TextField();
        tituloTarea.setPromptText("Nueva tarea");
        Button crearTarea = new Button("Añadir");
        Button borrarTarea = new Button("Eliminar");

        // --- sesiones (se rellenan al marcar una asignatura, igual que las tareas) ---
        Label tituloSesiones = new Label("Sesiones");
        Label huecoSesiones = new Label("Elige una asignatura");
        ListView<SesionEstudio> listaSesiones = new ListView<>();
        listaSesiones.setPlaceholder(huecoSesiones);

        TextField minutos = new TextField();
        minutos.setPromptText("Minutos");
        Button crearSesion = new Button("Registrar");
        Button borrarSesion = new Button("Eliminar");

        listaAsignaturas.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionada) -> {
                    listaTareas.getItems().clear();
                    listaSesiones.getItems().clear();
                    if (seleccionada == null) {
                        tituloTareas.setText("Tareas");
                        tituloSesiones.setText("Sesiones");
                        huecoTareas.setText("Elige una asignatura");
                        huecoSesiones.setText("Elige una asignatura");
                        return;
                    }
                    tituloTareas.setText("Tareas de " + seleccionada.getNombre());
                    tituloSesiones.setText("Sesiones de " + seleccionada.getNombre());
                    huecoTareas.setText("No hay tareas");
                    huecoSesiones.setText("No hay sesiones");
                    listaTareas.getItems().addAll(
                            tareas.listar(usuario.getId(), seleccionada.getId())
                    );
                    listaSesiones.getItems().addAll(
                            sesiones.listar(usuario.getId(), seleccionada.getId())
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
                listaSesiones.getItems().setAll(
                        sesiones.listar(usuario.getId(), seleccionada.getId())
                );
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        borrarAsignatura.setOnAction(evento -> {
            Asignatura seleccionada = listaAsignaturas.getSelectionModel().getSelectedItem();
            if (seleccionada == null) {
                mensaje.setText("Elige una asignatura");
                return;
            }
            try {
                asignaturas.eliminar(usuario.getId(), seleccionada.getId());
                mensaje.setText("");
                listaAsignaturas.getItems().setAll(asignaturas.listar(usuario.getId()));
                listaTareas.getItems().clear();
                listaSesiones.getItems().clear();
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        borrarTarea.setOnAction(evento -> {
            Asignatura asignatura = listaAsignaturas.getSelectionModel().getSelectedItem();
            Tarea tarea = listaTareas.getSelectionModel().getSelectedItem();
            if (tarea == null) {
                mensaje.setText("Elige una tarea");
                return;
            }
            try {
                tareas.eliminar(usuario.getId(), tarea.getId());
                mensaje.setText("");
                if (asignatura != null) {
                    listaTareas.getItems().setAll(
                            tareas.listar(usuario.getId(), asignatura.getId())
                    );
                }
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        borrarSesion.setOnAction(evento -> {
            Asignatura asignatura = listaAsignaturas.getSelectionModel().getSelectedItem();
            SesionEstudio sesion = listaSesiones.getSelectionModel().getSelectedItem();
            if (sesion == null) {
                mensaje.setText("Elige una sesión");
                return;
            }
            try {
                sesiones.eliminar(usuario.getId(), sesion.getId());
                mensaje.setText("");
                if (asignatura != null) {
                    listaSesiones.getItems().setAll(
                            sesiones.listar(usuario.getId(), asignatura.getId())
                    );
                }
            } catch (ValidacionException e) {
                mensaje.setText(e.getMessage());
            }
        });

        // --- estilos ---
        bienvenida.getStyleClass().add("titulo");
        tituloAsignaturas.getStyleClass().add("seccion-titulo");
        tituloTareas.getStyleClass().add("seccion-titulo");
        tituloSesiones.getStyleClass().add("seccion-titulo");
        mensaje.getStyleClass().add("mensaje-error");
        crearAsignatura.getStyleClass().add("boton-primario");
        crearTarea.getStyleClass().add("boton-primario");
        crearSesion.getStyleClass().add("boton-primario");
        borrarAsignatura.getStyleClass().add("boton-secundario");
        borrarTarea.getStyleClass().add("boton-secundario");
        borrarSesion.getStyleClass().add("boton-secundario");
        salir.getStyleClass().add("boton-secundario");

        // --- montaje: barra arriba y tres columnas ---
        Region hueco = new Region();
        HBox.setHgrow(hueco, Priority.ALWAYS);
        HBox barra = new HBox(12, bienvenida, hueco, salir);
        barra.setAlignment(Pos.CENTER_LEFT);

        VBox colAsignaturas = columna(tituloAsignaturas, listaAsignaturas, nombreAsignatura, crearAsignatura, borrarAsignatura);
        VBox colTareas = columna(tituloTareas, listaTareas, tituloTarea, crearTarea, borrarTarea);
        VBox colSesiones = columna(tituloSesiones, listaSesiones, minutos, crearSesion, borrarSesion);

        HBox columnas = new HBox(16, colAsignaturas, colTareas, colSesiones);
        HBox.setHgrow(colAsignaturas, Priority.ALWAYS);
        HBox.setHgrow(colTareas, Priority.ALWAYS);
        HBox.setHgrow(colSesiones, Priority.ALWAYS);

        VBox raiz = new VBox(16, barra, columnas, mensaje);
        raiz.getStyleClass().add("pantalla");

        Scene escena = new Scene(raiz, 980, 560);
        escena.getStylesheets().add(getClass().getResource("/estilos.css").toExternalForm());
        escenario.setMinWidth(800);
        escenario.setMinHeight(480);
        escenario.setScene(escena);

        FadeTransition fade = new FadeTransition(Duration.millis(250), raiz);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    // Una columna: título, lista, campo, añadir y eliminar
    private VBox columna(Label titulo, ListView<?> lista, TextField campo, Button crear, Button borrar) {
        lista.setPrefHeight(280);
        campo.setMaxWidth(Double.MAX_VALUE);
        crear.setMaxWidth(Double.MAX_VALUE);
        borrar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(crear, Priority.ALWAYS);
        HBox.setHgrow(borrar, Priority.ALWAYS);
        HBox botones = new HBox(8, crear, borrar);
        VBox caja = new VBox(10, titulo, lista, campo, botones);
        caja.getStyleClass().add("seccion");
        VBox.setVgrow(lista, Priority.ALWAYS);
        return caja;
    }
}
