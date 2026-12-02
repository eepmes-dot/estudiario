package com.estudiario.modelo;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

// Colores que puede tener una asignatura (de momento usamos el primero al crear).
public final class ColorAsignatura {
    private static final List<ColorAsignatura> DISPONIBLES = List.of(
            new ColorAsignatura("Azul", "#2C5F8A"),
            new ColorAsignatura("Verde", "#2E7D5B"),
            new ColorAsignatura("Teja", "#A15C45"),
            new ColorAsignatura("Morado", "#5C4D7A"),
            new ColorAsignatura("Gris", "#4F5D6B")
    );

    private final String nombre;
    private final String hex;

    private ColorAsignatura(String nombre, String hex) {
        this.nombre = nombre;
        this.hex = hex;
    }

    public static List<ColorAsignatura> disponibles() {
        return DISPONIBLES;
    }

    public static boolean esValido(String hex) {
        return buscar(hex) != null;
    }

    public static ColorAsignatura buscar(String hex) {
        if (hex == null) {
            return null;
        }
        for (ColorAsignatura color : DISPONIBLES) {
            if (color.hex.equalsIgnoreCase(hex)) {
                return color;
            }
        }
        return null;
    }

    public String getNombre() {
        return nombre;
    }

    public String getHex() {
        return hex;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof ColorAsignatura color && hex.equalsIgnoreCase(color.hex);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hex.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return nombre;
    }
}
