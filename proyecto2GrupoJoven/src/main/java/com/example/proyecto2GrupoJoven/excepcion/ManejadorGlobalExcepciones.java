package com.example.proyecto2GrupoJoven.excepcion;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

// Esta clase centraliza el tratamiento de los errores que se producen
// en los diferentes controladores, evitando tener que repetirlo en cada uno.
@ControllerAdvice
public class ManejadorGlobalExcepciones {
    // Si intento acceder a un recurso que no existe, devuelvo un error 404.
    // Paso el mensaje de la excepción a la plantilla correspondiente.
    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(RecursoNoEncontradoException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        return "errores/404";
    }

    // Gestiono los intentos de eliminar eventos que todavía tienen
    // relaciones que impiden su eliminación. En este caso devuelvo un 409.
    @ExceptionHandler(EventoNoEliminableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String eventoNoEliminable(EventoNoEliminableException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        return "errores/409";
    }

    // Hago lo mismo cuando no se puede eliminar un turno, por ejemplo,
    // porque existen ventas que dependen de él.
    @ExceptionHandler(TurnoNoEliminableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String turnoNoEliminable(TurnoNoEliminableException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        return "errores/409";
    }

    // También controlo los errores que devuelve la base de datos
    // cuando se incumple alguna restricción o relación entre registros.
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String integridad(DataIntegrityViolationException ex, Model model) {
        model.addAttribute("mensaje", "No se puede completar la operación porque el registro está relacionado con otros datos o incumple una restricción de unicidad.");
        return "errores/409";
    }

    // Controlo los datos o peticiones que no se pueden aceptar,
    // mostrando el mensaje que se ha generado desde el servicio.
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String solicitudIncorrecta(IllegalArgumentException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        return "errores/409";
    }
}