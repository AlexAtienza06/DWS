package com.example.proyecto2GrupoJoven.repositorio;

import com.example.proyecto2GrupoJoven.model.Venta;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

// Repositorio que utilizo para consultar y gestionar las ventas registradas.
public interface VentaRepositorio extends JpaRepository<Venta, Long> {
    // Recupero todas las ventas junto con los datos que necesito mostrar:
    // el turno, el evento, los detalles de cada venta y sus productos.
    // FETCH JOIN permite cargar estas relaciones en la misma consulta.
    // DISTINCT evita que aparezcan ventas repetidas por los JOIN.
    @Query("select distinct v from Venta v join fetch v.turno t join fetch t.evento left join fetch v.detalles d left join fetch d.producto order by v.id_venta asc")
    List<Venta> findAllCompleto();

    // Realizo la misma carga completa, pero buscando una única venta
    // mediante su identificador.
    // Devuelvo Optional por si no existe la venta solicitada.
    @Query("select distinct v from Venta v join fetch v.turno t join fetch t.evento left join fetch v.detalles d left join fetch d.producto where v.id_venta=:id")
    Optional<Venta> findCompletaById(@Param("id") Long id);

    /* FETCH JOIN: carga turno, evento, detalles y producto en la consulta del listado.
     */
}