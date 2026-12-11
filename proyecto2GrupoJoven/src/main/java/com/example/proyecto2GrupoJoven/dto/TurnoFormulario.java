package com.example.proyecto2GrupoJoven.dto;

import jakarta.validation.constraints.*;
import com.example.proyecto2GrupoJoven.model.EstadoTurno;

import java.time.LocalTime;

// Este record recoge los datos que se utilizan en el formulario de turnos.
// Algunos campos se reciben para mostrar información, aunque sus valores se calculan automáticamente desde el servicio.
public record TurnoFormulario(
        // Identificador del evento al que quiero asociar el turno.
        @NotNull(message = "Debes seleccionar un evento")
        Long id_evento,

        // Número del turno.
        Integer numero_turno,

        // Hora a la que comienza.
        LocalTime hora_inicio,

        // Duración del turno en minutos.
        Integer duracion,

        // Número de plazas disponibles. Permito entre 0 y 12 plazas.
        @NotNull
        @Min(0)
        @Max(value = 12, message = "El máximo son 12 plazas")
        Integer plazas,

        // Estado actual del turno.
        @NotNull
        EstadoTurno estadoTurno) {
}