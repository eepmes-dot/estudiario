package com.estudiario.servicio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Pruebas de los minutos al registrar una sesión.
// Si fallan estas reglas, no se llega a SQLite (por eso el repositorio puede ir a null).
class SesionServicioTest {

    private final SesionServicio servicio = new SesionServicio(null);

    @Test
    void minutosVaciosDaError() {
        ValidacionException error = assertThrows(
                ValidacionException.class,
                () -> servicio.crear(1, 1, "  ")
        );
        assertEquals("Escribe los minutos", error.getMessage());
    }

    @Test
    void minutosNoNumericosDaError() {
        ValidacionException error = assertThrows(
                ValidacionException.class,
                () -> servicio.crear(1, 1, "cuarenta")
        );
        assertEquals("Los minutos tienen que ser un número", error.getMessage());
    }

    @Test
    void minutosCeroDaError() {
        ValidacionException error = assertThrows(
                ValidacionException.class,
                () -> servicio.crear(1, 1, "0")
        );
        assertEquals("Los minutos tienen que estar entre 1 y 600", error.getMessage());
    }

    @Test
    void minutosPorEncimaDe600DaError() {
        ValidacionException error = assertThrows(
                ValidacionException.class,
                () -> servicio.crear(1, 1, "601")
        );
        assertEquals("Los minutos tienen que estar entre 1 y 600", error.getMessage());
    }
}
