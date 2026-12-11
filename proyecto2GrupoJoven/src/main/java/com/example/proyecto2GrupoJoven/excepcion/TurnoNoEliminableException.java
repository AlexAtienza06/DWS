package com.example.proyecto2GrupoJoven.excepcion;

// Esta excepción la utilizo cuando intento eliminar un turno
// que no se puede borrar porque tiene ventas asociadas.
public class TurnoNoEliminableException extends RuntimeException {
    // Envío el mensaje recibido a RuntimeException para conservarlo
    // y poder recuperarlo desde el manejador global de errores.
    public TurnoNoEliminableException(String mensaje) {
        super(mensaje);
    }
}