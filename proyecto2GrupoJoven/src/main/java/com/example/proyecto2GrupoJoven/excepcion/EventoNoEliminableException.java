package com.example.proyecto2GrupoJoven.excepcion;

// Creo esta excepción para controlar los casos en los que no se puede
// eliminar un evento, por ejemplo, cuando todavía tiene turnos relacionados.
public class EventoNoEliminableException extends RuntimeException {
    // Recibo el mensaje que quiero mostrar cuando se produce este error
    // y lo envío a la clase padre RuntimeException.
    public EventoNoEliminableException(String mensaje) {
        super(mensaje);
    }
}
