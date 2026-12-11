
package com.example.proyecto2GrupoJoven.dto;

import com.example.proyecto2GrupoJoven.model.EstadoProducto;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// Este record recoge los datos necesarios para crear y editar productos.
public record ProductoFormulario(
        // El nombre es obligatorio y tiene un máximo de 100 caracteres.
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100)
        String nombre,

        // La descripción puede dejarse vacía, pero no superar los 500 caracteres.
        @Size(max = 500)
        String descripcion,

        // El precio es obligatorio y no puede ser negativo.
        // Utilizo BigDecimal para trabajar con importes monetarios.
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        @Digits(integer = 6, fraction = 2)
        BigDecimal precio,

        // Cada producto debe tener uno de los estados definidos en el enum.
        @NotNull(message = "Selecciona un estado")
        EstadoProducto estado) {
}