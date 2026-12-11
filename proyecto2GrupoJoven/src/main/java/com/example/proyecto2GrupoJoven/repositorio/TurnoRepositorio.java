package com.example.proyecto2GrupoJoven.repositorio;

import com.example.proyecto2GrupoJoven.model.Turno;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;

import java.util.*;

// Repositorio donde concentro las consultas necesarias para gestionar los turnos.
public interface TurnoRepositorio extends JpaRepository<Turno, Long> {
    // Recupero todos los turnos ordenados por fecha del evento,
    // hora de inicio y número de turno.
    // EntityGraph permite cargar también el evento relacionado en esta consulta.
    @EntityGraph(attributePaths = {"evento"})
    @Query("SELECT t FROM Turno t ORDER BY t.evento.fecha ASC, t.hora_inicio ASC, t.numero_turno ASC")
    List<Turno> findAllByOrderByIdTurnoDesc();

    // Busco un turno por su identificador y cargo también su evento.
    // Devuelvo Optional porque puede que no exista ningún turno con ese ID.
    @EntityGraph(attributePaths = {"evento"})
    @Query("SELECT t FROM Turno t WHERE t.id_turno = :id")
    Optional<Turno> findCompletoByIdTurno(@Param("id") Long id);

    // Recupero los turnos de un evento concreto y los ordeno
    // por hora de inicio y número de turno.
    @EntityGraph(attributePaths = {"evento"})
    @Query("SELECT t FROM Turno t WHERE t.evento.id_evento = :idEvento ORDER BY t.hora_inicio ASC, t.numero_turno ASC")
    List<Turno> findByEvento_IdEventoOrderByNumeroTurnoAsc(@Param("idEvento") Long idEvento);

    // Obtengo el número de turno más alto que existe para un evento.
    // COALESCE devuelve 0 cuando todavía no hay ningún turno registrado.
    @Query("SELECT COALESCE(MAX(t.numero_turno), 0) FROM Turno t WHERE t.evento.id_evento = :idEvento")
    Integer siguienteNumeroBase(@Param("idEvento") Long idEvento);

    // Recupero los turnos de un evento ordenados de mayor a menor número.
    // Lo utilizo para localizar el último turno y calcular el siguiente.
    @EntityGraph(attributePaths = {"evento"})
    @Query("SELECT t FROM Turno t WHERE t.evento.id_evento = :idEvento ORDER BY t.numero_turno DESC")
    List<Turno> findUltimoPorNumero(@Param("idEvento") Long idEvento);

    // Compruebo si existe otro turno con el mismo número dentro del evento,
    // excluyendo el turno que estoy modificando.
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END " +
            "FROM Turno t WHERE t.evento.id_evento = :idEvento " +
            "AND t.numero_turno = :numero AND t.id_turno <> :idTurno")
    boolean existsByEvento_IdEventoAndNumeroTurnoAndIdTurnoNot(@Param("idEvento") Long idEvento, @Param("numero") Integer numero, @Param("idTurno") Long idTurno);

    // Compruebo si un evento tiene turnos asociados.
    // Esta comprobación se utiliza antes de permitir eliminar el evento.
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END " +
            "FROM Turno t WHERE t.evento.id_evento = :idEvento")
    boolean tieneTurnos(@Param("idEvento") Long idEvento);

    // Compruebo si un turno tiene alguna venta relacionada.
    // Si tiene ventas, no permito eliminarlo.
    @Query("SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END " +
            "FROM Turno t JOIN t.ventas v WHERE t.id_turno = :idTurno")
    boolean tieneVentas(@Param("idTurno") Long idTurno);

    /*
     * Esta consulta permite combinar la búsqueda por texto con el filtro
     * de un evento concreto.
     *
     * Busco por el título o el lugar del evento, sin distinguir
     * entre mayúsculas y minúsculas.
     *
     * También utilizo Pageable para permitir la paginación y ordenación.
     * EntityGraph carga el evento relacionado para poder mostrar sus datos
     * en Thymeleaf sin necesitar consultas adicionales.
     *
     * countQuery calcula el número total de turnos que cumplen los filtros.
     */
    @EntityGraph(attributePaths = {"evento"})
    @Query(value = "SELECT t FROM Turno t " +
            "JOIN t.evento e " +
            "WHERE (:texto IS NULL OR " +
            "LOWER(e.titulo) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
            "LOWER(e.lugar) LIKE LOWER(CONCAT('%', :texto, '%'))) " +
            "AND (:eventoId IS NULL OR e.id_evento = :eventoId)",
            countQuery = "SELECT COUNT(t) FROM Turno t " +
                    "JOIN t.evento e " +
                    "WHERE (:texto IS NULL OR " +
                    "LOWER(e.titulo) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
                    "LOWER(e.lugar) LIKE LOWER(CONCAT('%', :texto, '%'))) " +
                    "AND (:eventoId IS NULL OR e.id_evento = :eventoId)")
    Page<Turno> buscar(@Param("texto") String texto, @Param("eventoId") Long eventoId, Pageable pageable);
}