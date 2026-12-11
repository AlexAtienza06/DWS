package com.example.proyecto2GrupoJoven.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

// Esta clase define la clave primaria compuesta de DetalleVenta.
// Necesito utilizar dos identificadores porque cada detalle se relaciona
// con una venta y con un producto.
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DetalleVentaId implements Serializable {
    // Identificador de la venta a la que pertenece el detalle.
    private Long id_venta;
    // Identificador del producto que forma parte de esa venta.
    private Long id_producto;
}