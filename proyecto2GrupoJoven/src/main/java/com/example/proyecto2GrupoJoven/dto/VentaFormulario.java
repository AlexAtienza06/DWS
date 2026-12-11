package com.example.proyecto2GrupoJoven.dto;

import jakarta.validation.constraints.*;

// Utilizo este record para recoger los datos del formulario de ventas.
// En lugar de recibir directamente las entidades completas, trabajo
// con sus identificadores y con la cantidad que se quiere vender.
public record VentaFormulario(
        // Evento en el que se está realizando la venta.
        @NotNull(message = "Debes seleccionar un evento.")
        Long id_evento,

        // Turno al que se asocia la venta.
        @NotNull(message = "Debes seleccionar un turno.")
        Long id_turno,

        // Producto que se está vendiendo.
        @NotNull(message = "Debes seleccionar un producto.")
        Long id_producto,

        // Cantidad de unidades vendidas.
        // Establezco un mínimo de una unidad y un máximo de cien.
        @NotNull(message = "Debes indicar una cantidad.")
        @Min(value = 1, message = "La cantidad mínima es 1.")
        @Max(value = 100, message = "La cantidad máxima es 100.")
        Integer cantidad
) {
}