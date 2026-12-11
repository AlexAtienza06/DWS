package com.example.proyecto2GrupoJoven.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Represento cada uno de los turnos en los que se divide un evento.
// Un turno pertenece a un único evento y puede tener varias ventas asociadas.
@Entity
@Table(name = "Turno")
@Getter
@Setter
@NoArgsConstructor
public class Turno {
    // Identificador del turno generado automáticamente por la base de datos.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_turno;

    // Relación muchos a uno: varios turnos pueden pertenecer al mismo evento.
    // La clave externa id_evento permite saber a qué evento pertenece.
    // Utilizo LAZY para cargar el evento cuando sea necesario.
    @NotNull(message = "Debes seleccionar un evento")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    // Número que ocupa el turno dentro de su evento.
    // Tiene que estar entre el 1 y el 15.
    @NotNull(message = "El número de turno es obligatorio")
    @Min(1)
    @Max(15)
    @Column(nullable = false)
    private Integer numero_turno;

    // Hora a la que comienza el turno.
    @NotNull(message = "La hora de inicio es obligatoria")
    @Column(nullable = false)
    private LocalTime hora_inicio;

    // Duración del turno expresada en minutos.
    // Establezco un mínimo de 15 y un máximo de 840.
    @NotNull(message = "La duración es obligatoria")
    @Min(15)
    @Max(840)
    @Column(nullable = false)
    private Integer duracion;

    // Número de plazas disponibles para participar en el turno.
    // El valor permitido va desde 0 hasta 12.
    @NotNull(message = "Las plazas son obligatorias")
    @Min(0)
    @Max(value = 12, message = "El número de plazas máximo será 12")
    @Column(nullable = false)
    private Integer plazas;

    // Estado en el que se encuentra el turno.
    // Lo guardo como texto en la base de datos mediante EnumType.STRING.
    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoTurno estadoTurno = EstadoTurno.PENDIENTE;

    // Relación de uno a muchos: un turno puede tener varias ventas.
    // La relación se controla desde el atributo turno de la entidad Venta.
    @OneToMany(mappedBy = "turno", fetch = FetchType.LAZY)
    private List<Venta> ventas = new ArrayList<>();
}