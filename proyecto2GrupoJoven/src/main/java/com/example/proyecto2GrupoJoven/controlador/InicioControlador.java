package com.example.proyecto2GrupoJoven.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Este controlador se encarga de gestionar la página de entrada
// cuando el usuario accede directamente a la dirección principal.
@Controller
public class InicioControlador {
    // Cuando se accede a la raíz del proyecto, redirijo directamente
    // al apartado de eventos, que es la pantalla principal de la aplicación.
    @GetMapping("/")
    public String inicio() {
        return "redirect:/eventos";
    }
}