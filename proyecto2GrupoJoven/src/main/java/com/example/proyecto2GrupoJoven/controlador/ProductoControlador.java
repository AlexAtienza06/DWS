package com.example.proyecto2GrupoJoven.controlador;

import com.example.proyecto2GrupoJoven.dto.ProductoFormulario;
import com.example.proyecto2GrupoJoven.model.EstadoProducto;
import com.example.proyecto2GrupoJoven.servicio.ProductoServicio;

import jakarta.validation.Valid;

import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// Este controlador reúne las rutas que utilizo para gestionar el catálogo de productos del Grupo Joven.
@Controller
@RequestMapping("/productos")
public class ProductoControlador {
    // Servicio que contiene las operaciones relacionadas con los productos.
    private final ProductoServicio servicio;

    public ProductoControlador(ProductoServicio servicio) {
        this.servicio = servicio;
    }

    // Muestro todos los productos y permito buscar, ordenar y paginar.
    @GetMapping
    public String listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String sort,
            @PageableDefault(size = 8, sort = "nombre") Pageable pageable,
            Model model
    ) {
        // Recupero los productos que coinciden con la búsqueda y los envío al HTML.
        model.addAttribute("pagina", servicio.listar(q, pageable));

        // Mantengo el texto introducido en el buscador.
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("sort", sort);

        // Paso todos los estados posibles para poder mostrarlos en los selectores.
        model.addAttribute("estados", EstadoProducto.values());

        return "productos/lista";
    }

    // Preparo el formulario cuando quiero añadir un producto nuevo.
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        // Creo un formulario vacío con el precio a cero y el estado disponible.
        model.addAttribute(
                "formulario",
                new ProductoFormulario(
                        "", "",
                        java.math.BigDecimal.ZERO,
                        EstadoProducto.DISPONIBLE
                )
        );

        // Cargo los datos comunes que necesita el formulario.
        prepararFormulario(model, "nuevo");

        return "productos/formulario";
    }

    // Recibo los datos del nuevo producto y compruebo sus validaciones.
    @PostMapping
    public String crear(
            @Valid @ModelAttribute("formulario")
            ProductoFormulario formulario,
            BindingResult resultado,
            Model model
    ) {
        // Si algún campo no cumple las condiciones del DTO,
        // vuelvo a mostrar el formulario para que se pueda corregir.
        if (resultado.hasErrors()) {
            prepararFormulario(model, "nuevo");
            return "productos/formulario";
        }

        // Guardo el producto cuando todos los datos son correctos.
        servicio.guardar(formulario);

        return "redirect:/productos";
    }

    // Recupero un producto para cargar sus datos en el formulario de edición.
    @GetMapping("/{id}/editar")
    public String editar(
            @PathVariable Long id,
            Model model
    ) {
        var producto = servicio.obtener(id);

        // Paso al formulario los valores actuales del producto seleccionado.
        model.addAttribute(
                "formulario",
                new ProductoFormulario(
                        producto.getNombre(),
                        producto.getDescripcion(),
                        producto.getPrecio(),
                        producto.getEstado()
                )
        );

        model.addAttribute("id", id);

        prepararFormulario(model, "editar");

        return "productos/formulario";
    }

    // Recibo los cambios realizados en el formulario de edición.
    @PostMapping("/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("formulario")
            ProductoFormulario formulario,
            BindingResult resultado,
            Model model
    ) {
        // Si hay errores, mantengo el identificador y vuelvo al formulario.
        if (resultado.hasErrors()) {
            model.addAttribute("id", id);
            prepararFormulario(model, "editar");
            return "productos/formulario";
        }

        // Envío los nuevos datos al servicio para actualizar el producto.
        servicio.actualizar(id, formulario);

        return "redirect:/productos";
    }

    // Permito cambiar el estado de un producto sin tener que entrar
    // en el formulario completo de edición.
    @PostMapping("/{id}/estado")
    public String estado(@PathVariable Long id, @RequestParam EstadoProducto estado) {
        servicio.cambiarEstado(id, estado);
        return "redirect:/productos";
    }

    // Elimino el producto seleccionado.
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {

        servicio.eliminar(id);

        return "redirect:/productos";
    }

    // He creado este metodo para no repetir en varios sitios la carga
    // del modo del formulario y los estados disponibles.
    private void prepararFormulario(Model model, String modo) {

        model.addAttribute("modo", modo);
        model.addAttribute("estados", EstadoProducto.values());
    }
}