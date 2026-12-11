package com.example.proyecto2GrupoJoven.dto;

import java.time.*;

// Utilizo este DTO para representar la información de un evento
// cuando necesito mostrarlo en un listado, sin tener que utilizar
// directamente todos los atributos de la entidad Evento.
public record EventoListadoDto(
        // Identificador del evento.
        Long id,

        // Datos principales que se muestran en el listado.
        String titulo,
        LocalDate fecha,
        LocalTime hora,
        String lugar,

        // Número total de turnos asociados al evento.
        Long numeroTurnos
) {
}