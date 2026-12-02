package com.estudiario.servicio;

// Números para un resumen (asignaturas, tareas, minutos). Aún no se muestra en pantalla.
public final class Resumen {
    private final int asignaturas;
    private final int tareasPendientes;
    private final int minutosSemana;

    public Resumen(int asignaturas, int tareasPendientes, int minutosSemana) {
        this.asignaturas = asignaturas;
        this.tareasPendientes = tareasPendientes;
        this.minutosSemana = minutosSemana;
    }

    public int getAsignaturas() {
        return asignaturas;
    }

    public int getTareasPendientes() {
        return tareasPendientes;
    }

    public int getMinutosSemana() {
        return minutosSemana;
    }
}
