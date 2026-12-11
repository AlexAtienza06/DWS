package com.example.proyecto2GrupoJoven.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

// Esta entidad representa cada producto incluido dentro de una venta.
// Es necesaria porque una venta puede contener distintos productos
// y cada uno puede tener una cantidad y un precio unitario diferentes.
@Entity
@Table(name = "detalle_venta")
@Getter
@Setter
@NoArgsConstructor
public class DetalleVenta {
    // Utilizo una clave primaria compuesta porque el detalle se identifica
    // mediante la combinación del identificador de la venta y del producto.
    @EmbeddedId
    private DetalleVentaId id = new DetalleVentaId();

    // Relación con la venta a la que pertenece este detalle.
    // MapsId indica que esta relación forma parte de la clave primaria.
    @MapsId("id_venta")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_venta", nullable = false)
    private Venta venta;

    // Producto que se está incluyendo en la venta.
    // También forma parte de la clave primaria compuesta.
    @MapsId("id_producto")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    // Cantidad de unidades de ese producto que se han vendido.
    // Como mínimo tiene que ser una unidad.
    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer cantidad;

    // Guardo el precio que tenía el producto en el momento de realizar la venta.
    // Así, si posteriormente cambia el precio del catálogo, la venta antigua
    // mantiene el importe con el que se registró.
    @NotNull
    @DecimalMin("0.00")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal precio_unitario;

    // Calculo el importe de este detalle multiplicando el precio unitario
    // por la cantidad de productos vendidos.
    // Transient indica que este resultado no se almacena como columna.
    @Transient
    public BigDecimal getImporte() {
        return precio_unitario.multiply(BigDecimal.valueOf(cantidad));
    }
}