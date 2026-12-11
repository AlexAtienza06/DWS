package com.example.proyecto2GrupoJoven.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

// Entidad que representa los productos que se ofrecen desde el Grupo Joven.
// Cada producto tiene un nombre, una descripción, un precio y un estado.
@Entity
@Table(name = "producto")
@Getter
@Setter
@NoArgsConstructor
public class Producto {
    // Identificador único generado automáticamente.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_producto;

    // Nombre del producto. Es obligatorio y no puede superar los 100 caracteres.
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nombre;

    // Descripción opcional del producto, limitada a 500 caracteres.
    @Size(max = 500)
    @Column(length = 500)
    private String descripcion;

    // Precio del producto. Utilizo BigDecimal para evitar problemas
    // de precisión al trabajar con cantidades monetarias.
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
    @Digits(integer = 6, fraction = 2)
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal precio;

    // Estado actual del producto. Lo guardo como texto en la base de datos
    // para que se almacene el nombre del valor del enumerado.
    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoProducto estado = EstadoProducto.DISPONIBLE;
}