package com.example.proyecto2GrupoJoven.repositorio;

import com.example.proyecto2GrupoJoven.model.Evento;
import com.example.proyecto2GrupoJoven.dto.EventoListadoDto;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

// Repositorio encargado de acceder a los eventos almacenados en la base de datos.
public interface EventoRepositorio extends JpaRepository<Evento, Long> {
    // Utilizo una consulta JPQL para obtener los datos necesarios para el listado.
    // En lugar de recuperar toda la entidad Evento, construyo directamente
    // un EventoListadoDto que incluye también el número de turnos asociados.
    @Query(value = "select new com.example.proyecto2GrupoJoven.dto.EventoListadoDto(e.id_evento,e.titulo,e.fecha,e.hora,e.lugar,count(t.id_turno)) " +
            "from Evento e left join e.turnos t " +
            "where (:texto is null or lower(e.titulo) like lower(concat('%',:texto,'%')) or lower(e.lugar) like lower(concat('%',:texto,'%'))) " +
            "and (:lugar is null or lower(e.lugar) = lower(:lugar)) " +
            "group by e.id_evento,e.titulo,e.fecha,e.hora,e.lugar",

            // Esta segunda consulta calcula el número total de resultados
            // que necesita Spring para construir correctamente la paginación.
            countQuery = "select count(e) from Evento e " +
                    "where (:texto is null or lower(e.titulo) like lower(concat('%',:texto,'%')) or lower(e.lugar) like lower(concat('%',:texto,'%'))) " +
                    "and (:lugar is null or lower(e.lugar) = lower(:lugar))")
    Page<EventoListadoDto> buscar(@Param("texto") String texto, @Param("lugar") String lugar, Pageable pageable);

    // Recupero todos los eventos ordenados desde la fecha más reciente.
    // Utilizo este metodo, por ejemplo, para rellenar los desplegables.
    List<Evento> findAllByOrderByFechaDesc();

    // Compruebo si ya existe un evento con el mismo título y fecha.
    // LOWER permite que la comparación no distinga entre mayúsculas y minúsculas.
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Evento e WHERE lower(e.titulo) = lower(:titulo) AND e.fecha = :fecha")
    boolean existeTituloEnFecha(@Param("titulo") String titulo, @Param("fecha") java.time.LocalDate fecha);

    // Hago una comprobación parecida a la anterior, pero excluyo el evento
    // que estoy editando para que no se considere duplicado a sí mismo.
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Evento e WHERE lower(e.titulo) = lower(:titulo) AND e.fecha = :fecha AND e.id_evento <> :id")
    boolean existeTituloEnFechaOtroEvento(@Param("titulo") String titulo, @Param("fecha") java.time.LocalDate fecha, @Param("id") Long id);
    /* JPQL + proyección DTO: el listado agrupa los turnos y devuelve su contador
     * en EventoListadoDto; countQuery permite calcular las páginas.
     * SQL a inspeccionar en Hibernate: SELECT de evento con LEFT JOIN de turno,
     * GROUP BY de los campos del evento y consulta COUNT independiente.
     */
}