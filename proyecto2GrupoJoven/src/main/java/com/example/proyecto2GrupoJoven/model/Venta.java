package com.example.proyecto2GrupoJoven.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Esta entidad representa una venta realizada durante un turno.
// Además de guardar cuándo se ha realizado, contiene sus detalles de venta.
@Entity
@Table(name = "Venta")
@Getter
@Setter
@NoArgsConstructor
public class Venta {
    // Identificador único de cada venta.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_venta;

    // Relación muchos a uno: varias ventas pueden estar asociadas
    // al mismo turno. Guardo la referencia mediante id_turno.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_turno", nullable = false)
    private Turno turno;

    // Fecha y hora exactas en las que se registra la venta.
    @Column(nullable = false)
    private LocalDateTime fecha;

    // Una venta puede contener varios detalles, uno por cada producto.
    // Cascade ALL permite guardar los detalles junto con la venta.
    // orphanRemoval elimina los detalles que dejan de estar relacionados.
    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DetalleVenta> detalles = new ArrayList<>();

    // Este metodo añade un detalle a la venta y establece también
    // la relación inversa para que ambas entidades queden sincronizadas.
    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(detalle);
        detalle.setVenta(this);
    }
}