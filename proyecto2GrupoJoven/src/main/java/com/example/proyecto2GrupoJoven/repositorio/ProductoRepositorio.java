package com.example.proyecto2GrupoJoven.repositorio;

import com.example.proyecto2GrupoJoven.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// Repositorio que utilizo para acceder a los productos.
// Al extender JpaRepository ya dispongo de métodos para guardar,
// buscar, modificar y eliminar registros.
public interface ProductoRepositorio extends JpaRepository<Producto, Long> {
    /*
     * Utilizo una consulta derivada de Spring Data JPA.
     * No necesito escribir el SQL porque Spring interpreta el nombre del metodo.
     *
     * Busca productos cuyo nombre contenga el texto que recibe.
     * IgnoreCase hace que la búsqueda no distinga entre mayúsculas y minúsculas.
     * Pageable permite dividir los resultados en páginas.
     *
     * También se genera una consulta COUNT para conocer el total de resultados.
     */
    Page<Producto> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
}