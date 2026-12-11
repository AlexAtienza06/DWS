package com.example.proyecto2GrupoJoven.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Esta es la entidad que representa los eventos organizados por el Grupo Joven.
// Cada evento puede tener varios turnos asociados.
@Entity
@Table(name = "Evento")
@Getter
@Setter
@NoArgsConstructor
public class Evento {
    // Identificador único del evento. La base de datos genera su valor automáticamente.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_evento;

    // El título es obligatorio y tiene un máximo de 150 caracteres.
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String titulo;

    // Fecha en la que se celebra el evento.
    @NotNull(message = "La fecha es obligatoria")
    @Column(nullable = false)
    private LocalDate fecha;

    // Hora de comienzo del evento.
    @NotNull(message = "La hora es obligatoria")
    @Column(nullable = false)
    private LocalTime hora;

    // Lugar donde se va a realizar.
    @NotBlank(message = "El lugar es obligatorio")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String lugar;

    // Descripción opcional para explicar en qué consiste el evento.
    @Size(max = 500)
    @Column(length = 500)
    private String descripcion;

    // Guardo la duración común de los turnos de este evento.
    // Por defecto establezco 60 minutos.
    @Column(name = "duracion_turno")
    private Integer duracionTurno = 60;

    // Relación de uno a muchos: un evento puede tener varios turnos.
    // mappedBy indica que la relación se controla desde el atributo evento
    // de la entidad Turno.
    // LAZY hace que los turnos se carguen cuando realmente se necesitan.
    @OneToMany(mappedBy = "evento", fetch = FetchType.LAZY)
    private List<Turno> turnos = new ArrayList<>();
}