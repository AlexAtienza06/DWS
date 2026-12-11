package com.example.proyecto2GrupoJoven.excepcion;

// Utilizo esta excepción cuando intento acceder a un registro
// que no existe en la base de datos, como un evento o un producto.
public class RecursoNoEncontradoException extends RuntimeException {
    // Recibo el mensaje concreto del error para poder mostrarlo después.
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}