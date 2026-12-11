package com.example.proyecto2GrupoJoven.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

// Este record recoge los datos que necesito cuando creo o modifico un evento.
// También incluye las validaciones para evitar que se introduzcan datos incorrectos.
public record EventoFormulario(
        // El título es obligatorio y no puede superar los 150 caracteres.
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150)
        String titulo,

        // La fecha y la hora son necesarias para registrar el evento.
        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,
        @NotNull(message = "La hora es obligatoria")
        LocalTime hora,

        // También obligo a indicar dónde se realizará el evento.
        @NotBlank(message = "El lugar es obligatorio")
        @Size(max = 150)
        String lugar,

        // La descripción es opcional, pero tiene un máximo de 500 caracteres.
        @Size(max = 500)
        String descripcion,

        // Indico cuántos turnos se van a crear para el evento.
        // No se permiten más de quince turnos ni turnos negativos.
        @NotNull(message = "Debes indicar el número de turnos")
        @Min(value = 0, message = "El número de turnos no puede ser negativo")
        @Max(value = 15, message = "No puedes crear más de 15 turnos")
        Integer numeroTurnos,

        // Establezco la duración de cada turno en minutos.
        // El mínimo es de 15 minutos y el máximo de 840.
        @NotNull(message = "Debes indicar la duración")
        @Min(value = 15, message = "La duración mínima es de 15 minutos")
        @Max(value = 840, message = "La duración máxima es de 840 minutos")
        Integer duracionTurno
) {
}