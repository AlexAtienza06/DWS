package com.example.proyecto2GrupoJoven.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalTime;

/**
 *
 *
 */
@Entity
@Table(name = "Turno")
@Getter
@Setter
@NoArgsConstructor
public class Turno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_turno;


    @NotNull(message = "El numero del turno es obligatoria")
    @Min(value = 1, message = "El primer turno será el 1")
    @Max(value = 15, message = "El último número de turno como máximo será el 15")
    @Column(nullable = false)
    private Integer numero_turno;


    @NotNull(message = "La duración es obligatoria")
    @Min(value = 30, message = "La duración mínima es de 30 minutos")
    @Max(value = 120, message = "La duración máxima es de 120 minutos")
    @Column(nullable = false)
    private Integer duracion;

    @Column(nullable = false)
    private LocalTime hora_inicio;

    @NotNull(message = "Determinar el número de plazas es obligatoria")
    @Min(value = 0, message = "El número de plazas mínimo será 0")
    @Max(value = 12, message = "El número de plazas máximo será 12")
    @Column(nullable = false)
    private Integer plazas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoTurno estadoTurno;
}