package com.example.proyecto2GrupoJoven.model;

// Defino los diferentes estados que puede tener un producto.
// Así evito utilizar textos libres y trabajo siempre con unos valores controlados.
public enum EstadoProducto {
    // El producto se puede vender.
    DISPONIBLE,

    // Actualmente no quedan unidades disponibles.
    SIN_STOCK,

    // El producto se ha retirado temporalmente del catálogo.
    RETIRADO_TEMPORALMENTE,

    // El producto se ha retirado definitivamente.
    RETIRADO
}
