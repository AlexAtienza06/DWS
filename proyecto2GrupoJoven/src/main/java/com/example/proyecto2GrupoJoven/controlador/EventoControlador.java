package com.example.proyecto2GrupoJoven.controlador;

import com.example.proyecto2GrupoJoven.dto.*;
import com.example.proyecto2GrupoJoven.servicio.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// Indico que esta clase se encarga de gestionar las peticiones relacionadas con los eventos y que todas sus rutas empiezan por /eventos.
@Controller
@RequestMapping("/eventos")
public class EventoControlador {
    // Utilizo el servicio para realizar las operaciones con los eventos.
    private final EventoServicio servicio;

    // Recibo el servicio por el constructor para poder utilizarlo en la clase.
    public EventoControlador(EventoServicio s) {
        servicio = s;
    }

    // Muestro el listado de eventos. También permito buscar por texto, ordenar los resultados y dividirlos en páginas.
    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false) String sort,
                         @PageableDefault(size = 8, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable, Model m) {
        // Envío los filtros y la paginación al servicio y guardo el resultado
        // en el modelo para poder recorrer los eventos desde el HTML.
        m.addAttribute("pagina", servicio.listar(q, pageable));

        // Mantengo el texto de búsqueda para que no desaparezca del buscador.
        m.addAttribute("q", q == null ? "" : q);

        // También paso el criterio de ordenación a la plantilla.
        m.addAttribute("sort", sort);

        return "eventos/lista";
    }

    // Muestro el formulario vacío cuando quiero registrar un evento nuevo.
    @GetMapping("/nuevo")
    public String nuevo(Model m) {
        // Creo un formulario con valores iniciales para que Thymeleaf
        // pueda enlazar los campos desde el primer momento.
        m.addAttribute("formulario", new EventoFormulario("", null, null, "", "", 1, 60));

        // Indico que el formulario se está utilizando para crear un evento.
        m.addAttribute("modo", "nuevo");

        return "eventos/formulario";
    }

    // Recibo los datos del formulario y compruebo que cumplen las validaciones.
    @PostMapping
    public String crear(@Valid @ModelAttribute("formulario") EventoFormulario f, BindingResult br, Model m) {
        // Además de las validaciones del DTO, compruebo que no exista otro evento con el mismo título y la misma fecha.
        if (!br.hasErrors() && servicio.existeTituloFecha(f.titulo(), f.fecha())) {
            br.rejectValue("titulo", "evento.duplicado", "Ya existe un evento con ese nombre en esa fecha.");
        }

        // Si hay algún error, vuelvo a mostrar el formulario para corregirlo.
        if (br.hasErrors()) {
            m.addAttribute("modo", "nuevo");
            return "eventos/formulario";
        }

        // Si todo está correcto, envío los datos al servicio para guardarlos.
        servicio.guardar(f);

        return "redirect:/eventos?guardado";
    }

    // Busco el evento por su identificador y preparo sus datos para mostrarlos en el formulario de edición.
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model m) {
        m.addAttribute("formulario", servicio.formularioEdicion(id));
        m.addAttribute("modo", "editar");
        m.addAttribute("id", id);

        return "eventos/formulario";
    }

    // Recibo los cambios realizados sobre un evento existente.
    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("formulario") EventoFormulario f, BindingResult br, Model m) {
        // Compruebo que no haya otro evento diferente con el mismo título y fecha. Excluyo el propio evento que estoy modificando.
        if (!br.hasErrors() && servicio.existeTituloFechaOtroEvento(f.titulo(), f.fecha(), id)) {
            br.rejectValue("titulo", "evento.duplicado", "Ya existe otro evento con ese nombre en esa fecha.");
        }

        // Si hay errores, vuelvo al formulario conservando el modo de edición.
        if (br.hasErrors()) {
            m.addAttribute("modo", "editar");
            m.addAttribute("id", id);
            return "eventos/formulario";
        }

        // Actualizo el evento y vuelvo al listado.
        servicio.actualizar(id, f);

        return "redirect:/eventos?actualizado";
    }

    // Elimino el evento seleccionado utilizando su identificador.
    // La operación se realiza mediante POST y no mediante GET.
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        servicio.eliminar(id);

        return "redirect:/eventos?eliminado";
    }
}