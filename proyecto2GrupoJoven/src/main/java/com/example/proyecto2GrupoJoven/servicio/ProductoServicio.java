package com.example.proyecto2GrupoJoven.servicio;

import com.example.proyecto2GrupoJoven.model.*;
import com.example.proyecto2GrupoJoven.dto.ProductoFormulario;
import com.example.proyecto2GrupoJoven.repositorio.ProductoRepositorio;
import com.example.proyecto2GrupoJoven.excepcion.RecursoNoEncontradoException;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Aquí gestiono las operaciones de negocio relacionadas con los productos.
@Service
public class ProductoServicio {
    private final ProductoRepositorio repo;

    public ProductoServicio(ProductoRepositorio repo) {
        this.repo = repo;
    }

    // Recupero los productos. Si el usuario no ha buscado nada,
    // muestro todos los productos; en caso contrario, filtro por nombre.
    @Transactional(readOnly = true)
    public Page<Producto> listar(String q, Pageable pageable) {
        return q == null || q.isBlank() ? repo.findAll(pageable) : repo.findByNombreContainingIgnoreCase(q.trim(), pageable);
    }

    // Busco un producto por su identificador.
    // Si no existe, lanzo la excepción correspondiente.
    @Transactional(readOnly = true)
    public Producto obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto solicitado."));
    }

    // Creo un producto nuevo utilizando los datos del formulario.
    @Transactional
    public void guardar(ProductoFormulario formulario) {
        Producto producto = new Producto();

        // Copio los datos recibidos y guardo el nuevo producto.
        copiar(formulario, producto);
        repo.save(producto);
    }

    // Recupero el producto existente y sustituyo sus datos
    // por los que se han recibido desde el formulario.
    @Transactional
    public void actualizar(Long id, ProductoFormulario formulario) {
        Producto producto = obtener(id);
        copiar(formulario, producto);
    }

    // Metodo auxiliar para asignar a la entidad los datos del formulario.
    // Así evito repetir las mismas asignaciones al crear y modificar.
    private void copiar(ProductoFormulario formulario, Producto producto) {
        producto.setNombre(formulario.nombre());
        producto.setDescripcion(formulario.descripcion());
        producto.setPrecio(formulario.precio());
        producto.setEstado(formulario.estado());
    }

    // Cambio únicamente el estado del producto seleccionado.
    @Transactional
    public void cambiarEstado(Long id, EstadoProducto estado) {
        Producto producto = obtener(id);
        producto.setEstado(estado);
    }

    // Elimino el producto después de comprobar que existe.
    @Transactional
    public void eliminar(Long id) {
        repo.delete(obtener(id));
    }
}