package com.example.proyecto2GrupoJoven.model;

// Enum que utilizo para controlar la situación en la que se encuentra cada turno.
public enum EstadoTurno {
    // El turno está creado, pero todavía no ha comenzado.
    PENDIENTE,

    // El turno se está desarrollando.
    EN_PROGRESO,

    // El turno se ha aplazado.
    POSPUESTO,

    // El turno ya ha terminado.
    FINALIZADO,

    // El turno se ha cancelado.
    CANCELADO
}