package com.example.proyecto2GrupoJoven.controlador;

import com.example.proyecto2GrupoJoven.dto.*;
import com.example.proyecto2GrupoJoven.model.*;
import com.example.proyecto2GrupoJoven.servicio.*;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// Gestiono desde aquí las peticiones relacionadas con los turnos que se crean para participar en los diferentes eventos.
@Controller
@RequestMapping("/turnos")
public class TurnoControlador {
    private final TurnoServicio servicio;

    public TurnoControlador(TurnoServicio s) {
        servicio = s;
    }

    // Cargo los eventos y los estados posibles para utilizarlos en los desplegables del formulario de turnos.
    private void opciones(Model m) {
        m.addAttribute("eventos", servicio.listarEventos());
        m.addAttribute("estados", EstadoTurno.values());
    }

    // Muestro los turnos registrados y permito filtrar por texto o evento.
    @GetMapping
    public String listar(@RequestParam(required = false) String q, @RequestParam(required = false) Long eventoId, @RequestParam(required = false) String sort, @PageableDefault(size = 8, sort = {"evento.fecha", "hora_inicio", "numero_turno"}) Pageable pageable, Model m) {
        // Realizo la búsqueda desde el servicio, aplicando los filtros y la paginación.
        Page<Turno> pagina = servicio.buscar(q, eventoId, pageable);

        // Envío la página completa y su contenido a la plantilla.
        m.addAttribute("pagina", pagina);
        m.addAttribute("turnos", pagina.getContent());

        // También envío los eventos para poder seleccionar uno como filtro.
        m.addAttribute("eventos", servicio.listarEventos());
        m.addAttribute("eventoSeleccionado", eventoId);

        // Mantengo los filtros utilizados por el usuario.
        m.addAttribute("q", q == null ? "" : q);
        m.addAttribute("sort", sort);

        return "turnos/lista";
    }

    // Preparo un formulario vacío para registrar un turno nuevo.
    @GetMapping("/nuevo")
    public String nuevo(Model m) {
        m.addAttribute("formulario", new TurnoFormulario(null, null, null, null, 0, EstadoTurno.PENDIENTE));
        m.addAttribute("modo", "nuevo");
        // Cargo los eventos y estados que aparecerán en los desplegables.
        opciones(m);

        return "turnos/formulario";
    }

    // Recibo los datos del formulario para crear un turno.
    @PostMapping
    public String crear(@Valid @ModelAttribute("formulario") TurnoFormulario f, BindingResult br, Model m) {
        // Compruebo que el evento seleccionado no haya alcanzado ya el máximo permitido de 15 turnos.
        if (!br.hasErrors() && !servicio.puedeAgregarTurno(f.id_evento())) {
            br.rejectValue("id_evento", "turno.maximo",
                    "Este evento ya tiene el máximo de 15 turnos.");
        }

        // Si hay errores, vuelvo al formulario y recargo los desplegables.
        if (br.hasErrors()) {
            m.addAttribute("modo", "nuevo");
            opciones(m);
            return "turnos/formulario";
        }

        // Creo el turno y vuelvo al listado filtrado por el evento elegido.
        servicio.guardar(f);
        return "redirect:/turnos?eventoId=" + f.id_evento();
    }

    // Recupero el turno seleccionado para mostrar sus datos en el formulario.
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model m) {
        Turno t = servicio.obtener(id);

        // Creo el DTO con los datos actuales del turno.
        m.addAttribute("formulario", new TurnoFormulario(t.getEvento().getId_evento(), t.getNumero_turno(), t.getHora_inicio(), t.getDuracion(), t.getPlazas(), t.getEstadoTurno()));

        m.addAttribute("turno", t);
        m.addAttribute("modo", "editar");
        m.addAttribute("id", id);

        opciones(m);

        return "turnos/formulario";
    }

    // Recibo los cambios del turno y compruebo que los datos sean válidos.
    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("formulario") TurnoFormulario f, BindingResult br, Model m) {
        // Si hay errores, vuelvo a cargar los datos necesarios para que el formulario se pueda mostrar correctamente otra vez.
        if (br.hasErrors()) {
            m.addAttribute("modo", "editar");
            m.addAttribute("id", id);
            m.addAttribute("turno", servicio.obtener(id));
            opciones(m);
            return "turnos/formulario";
        }

        // Actualizo el turno y regreso al listado del evento correspondiente.
        servicio.actualizar(id, f);
        return "redirect:/turnos?eventoId=" + f.id_evento();
    }

    // Cambio el estado de un turno directamente desde el listado.
    @PostMapping("/{id}/estado")
    public String estado(@PathVariable Long id, @RequestParam EstadoTurno estado, @RequestParam(required = false) Long eventoId) {
        servicio.cambiarEstado(id, estado);

        // Si venía de un listado filtrado, mantengo ese filtro al volver.
        return eventoId == null ? "redirect:/turnos" : "redirect:/turnos?eventoId=" + eventoId;
    }

    // Elimino el turno indicado. Mantengo también el filtro del evento si el usuario estaba consultando solamente sus turnos.
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @RequestParam(required = false) Long eventoId) {
        servicio.eliminar(id);
        return eventoId == null ? "redirect:/turnos" : "redirect:/turnos?eventoId=" + eventoId;
    }
}