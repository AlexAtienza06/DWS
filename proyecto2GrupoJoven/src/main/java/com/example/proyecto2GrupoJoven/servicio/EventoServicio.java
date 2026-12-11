package com.example.proyecto2GrupoJoven.servicio;

import com.example.proyecto2GrupoJoven.model.*;
import com.example.proyecto2GrupoJoven.dto.*;
import com.example.proyecto2GrupoJoven.repositorio.*;
import com.example.proyecto2GrupoJoven.excepcion.*;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

// Aquí concentro la lógica relacionada con los eventos,
// incluyendo la creación automática de sus turnos.
@Service
public class EventoServicio {
    // Repositorio para acceder a los eventos y repositorio para sus turnos.
    private final EventoRepositorio repo;
    private final TurnoRepositorio turnos;

    // Recibo ambos repositorios mediante inyección por constructor.
    public EventoServicio(EventoRepositorio repo, TurnoRepositorio turnos) {
        this.repo = repo;
        this.turnos = turnos;
    }

    // Recupero los eventos mediante la consulta de búsqueda del repositorio.
    // Si no se introduce ningún texto, envío null para no aplicar ese filtro.
    // También recibo Pageable para gestionar la paginación.
    @Transactional(readOnly = true)
    public Page<EventoListadoDto> listar(String texto, Pageable pageable) {
        return repo.buscar(texto == null || texto.isBlank() ? null : texto.trim(), null, pageable
        );
    }

    // Busco un evento por su ID. Si no existe, lanzo una excepción
    // que posteriormente será gestionada por el manejador global.
    @Transactional(readOnly = true)
    public Evento obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento solicitado."));
    }

    // Preparo los datos que necesito para rellenar el formulario de edición.
    @Transactional(readOnly = true)
    public EventoFormulario formularioEdicion(Long id) {
        Evento e = obtener(id);

        // Cuento los turnos que tiene actualmente el evento.
        int cantidad = e.getTurnos().size();

        // Recupero la duración configurada. Si no existe, utilizo
        // la duración del primer turno o 60 minutos como valor inicial.
        int duracion = e.getDuracionTurno() != null ? e.getDuracionTurno() : (cantidad == 0 ? 60 : e.getTurnos().get(0).getDuracion());

        // Devuelvo un DTO con los datos actuales del evento.
        // Math.max evita enviar un número de turnos negativo al formulario.
        return new EventoFormulario(e.getTitulo(), e.getFecha(), e.getHora(), e.getLugar(), e.getDescripcion(), Math.max(0, cantidad), duracion);
    }

    // Compruebo si ya existe un evento con el mismo título y fecha.
    @Transactional(readOnly = true)
    public boolean existeTituloFecha(String titulo, java.time.LocalDate fecha) {
        return repo.existeTituloEnFecha(titulo.trim(), fecha);
    }

    // Compruebo si existe otro evento con el mismo título y fecha,
    // excluyendo el que estoy editando.
    @Transactional(readOnly = true)
    public boolean existeTituloFechaOtroEvento(String titulo, java.time.LocalDate fecha, Long id) {
        return repo.existeTituloEnFechaOtroEvento(titulo.trim(), fecha, id);
    }

    // Creo un evento nuevo y genero automáticamente sus turnos.
    @Transactional
    public void guardar(EventoFormulario f) {
        Evento e = new Evento();

        // Copio los datos del formulario a la entidad.
        copiar(f, e);
        e.setDuracionTurno(f.duracionTurno());

        // Guardo primero el evento para obtener su identificador
        // y poder utilizarlo al crear los turnos.
        e = repo.save(e);

        // La primera hora de turno coincide con la hora de inicio del evento.
        LocalTime horaTurno = e.getHora();

        // Creo tantos turnos como se hayan indicado en el formulario.
        for (int numero = 1; numero <= f.numeroTurnos(); numero++) {
            Turno turno = new Turno();

            // Relaciono el nuevo turno con el evento recién creado.
            turno.setEvento(e);
            turno.setNumero_turno(numero);
            turno.setHora_inicio(horaTurno);
            turno.setDuracion(f.duracionTurno());

            // Los turnos nuevos empiezan sin plazas asignadas y pendientes.
            turno.setPlazas(0);
            turno.setEstadoTurno(EstadoTurno.PENDIENTE);

            // Guardo el turno.
            turnos.save(turno);

            // Calculo la hora de inicio del siguiente turno.
            horaTurno = horaTurno.plusMinutes(f.duracionTurno());
        }
    }

    // Actualizo los datos de un evento que ya existe.
    @Transactional
    public void actualizar(Long id, EventoFormulario f) {
        Evento e = obtener(id);

        // Actualizo los datos generales del evento.
        e.setTitulo(f.titulo());
        e.setFecha(f.fecha());
        e.setHora(f.hora());
        e.setLugar(f.lugar());
        e.setDescripcion(f.descripcion());

        // Recupero los turnos del evento para actualizar sus horarios
        // según la nueva hora de inicio y duración.
        // Mantengo el número y el estado que tenía cada turno.
        List<Turno> turnosEvento = turnos.findByEvento_IdEventoOrderByNumeroTurnoAsc(id);
        LocalTime hora = f.hora();

        for (Turno turno : turnosEvento) {
            turno.setHora_inicio(hora);
            turno.setDuracion(f.duracionTurno());
            // El siguiente turno empieza cuando termina el anterior.
            hora = hora.plusMinutes(f.duracionTurno());
        }

        // Actualizo también la duración general del evento.
        e.setDuracionTurno(f.duracionTurno());
    }

    // Metodo auxiliar para copiar los datos del DTO a la entidad Evento.
    // Lo reutilizo al crear un evento para no repetir las asignaciones.
    private void copiar(EventoFormulario f, Evento e) {
        e.setTitulo(f.titulo());
        e.setFecha(f.fecha());
        e.setHora(f.hora());
        e.setLugar(f.lugar());
        e.setDescripcion(f.descripcion());
    }

    // Elimino un evento siempre que no tenga turnos relacionados.
    @Transactional
    public void eliminar(Long id) {
        Evento evento = obtener(id);
        // Antes de borrar, compruebo si existen turnos asociados.
        // Si los hay, lanzo una excepción para evitar eliminar el evento.
        if (turnos.tieneTurnos(id)) {
            throw new EventoNoEliminableException(
                    "No se puede eliminar el evento \"" + evento.getTitulo() +
                            "\" porque tiene turnos asociados. Elimina primero sus turnos."
            );
        }
        // Si no tiene turnos, puedo eliminarlo.
        repo.delete(evento);
    }
}
