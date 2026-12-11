package com.example.proyecto2GrupoJoven.controlador;

import com.example.proyecto2GrupoJoven.dto.*;
import com.example.proyecto2GrupoJoven.model.*;
import com.example.proyecto2GrupoJoven.servicio.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Este controlador se encarga de gestionar las ventas de productos que se realizan durante los diferentes turnos de los eventos.
@Controller
@RequestMapping("/ventas")
public class VentaControlador {
    private final VentaServicio servicio;

    public VentaControlador(VentaServicio s) {
        servicio = s;
    }

    // Cargo los eventos y productos disponibles para los desplegables que aparecen cuando se registra una venta.
    private void opciones(Model m) {
        m.addAttribute("eventos", servicio.listarEventos());
        m.addAttribute("productos", servicio.listarProductos());
    }

    // Muestro todas las ventas que se han registrado.
    @GetMapping
    public String listar(Model m) {
        m.addAttribute("ventas", servicio.listar());
        return "ventas/lista";
    }

    // Preparo el formulario para registrar una venta nueva.
    @GetMapping("/nueva")
    public String nueva(Model m) {
        m.addAttribute("formulario", new VentaFormulario(null, null, null, 1));
        opciones(m);

        return "ventas/formulario";
    }

    // Esta ruta devuelve los turnos de un evento en formato JSON.
    // La utilizo para cargar dinámicamente los turnos cuando se selecciona un evento en el formulario, sin tener que recargar toda la página.
    @GetMapping("/turnos")
    @ResponseBody
    public List<TurnoOpcion> turnosPorEvento(
            @RequestParam Long idEvento) {

        // Recupero los turnos del evento y transformo cada uno en una opción sencilla con su identificador, número y hora.
        return servicio.listarTurnosPorEvento(idEvento)
                .stream()
                .map(t -> new TurnoOpcion(t.getId_turno(), t.getNumero_turno(), t.getHora_inicio().toString()))
                .toList();
    }

    // Recibo los datos del formulario para registrar una venta.
    @PostMapping
    public String crear(@Valid @ModelAttribute("formulario") VentaFormulario f, BindingResult br, Model m) {
        // Si falta algún dato o no cumple las validaciones,
        // vuelvo a mostrar el formulario con sus opciones.
        if (br.hasErrors()) {
            opciones(m);
            return "ventas/formulario";
        }

        // Registro la venta a través del servicio.
        servicio.guardar(f);

        return "redirect:/ventas";
    }

    // Elimino una venta utilizando el identificador recibido en la URL.
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return "redirect:/ventas";
    }

    // Creo este record para enviar al JavaScript únicamente los datos que necesita para rellenar el desplegable de turnos.
    public record TurnoOpcion(
            Long id,
            Integer numero,
            String hora) {
    }
}