package com.example.proyecto2GrupoJoven.servicio;

import com.example.proyecto2GrupoJoven.model.*;
import com.example.proyecto2GrupoJoven.dto.*;
import com.example.proyecto2GrupoJoven.repositorio.*;
import com.example.proyecto2GrupoJoven.excepcion.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;

// En esta clase concentro la lógica de los turnos:
// creación, modificación, búsqueda, cambios de estado y eliminación.
@Service
public class TurnoServicio {
    private final TurnoRepositorio repo;
    private final EventoRepositorio eventos;

    public TurnoServicio(TurnoRepositorio r, EventoRepositorio e) {
        repo = r;
        eventos = e;
    }

    // Recupero los eventos ordenados por fecha para utilizarlos
    // en los desplegables de selección.
    @Transactional(readOnly = true)
    public List<Evento> listarEventos() {
        return eventos.findAllByOrderByFechaDesc();
    }

    // Recupero todos los turnos.
    @Transactional(readOnly = true)
    public List<Turno> listar() {
        return repo.findAllByOrderByIdTurnoDesc();
    }

    // Recupero los turnos de un evento concreto.
    // Si no se recibe un identificador, devuelvo todos.
    @Transactional(readOnly = true)
    public List<Turno> listarPorEvento(Long idEvento) {
        if (idEvento == null) return listar();

        // Compruebo que el evento seleccionado exista antes de buscar sus turnos.
        if (!eventos.existsById(idEvento)) {
            throw new RecursoNoEncontradoException("No existe el evento seleccionado.");
        }

        return repo.findByEvento_IdEventoOrderByNumeroTurnoAsc(idEvento);
    }

    // Realizo una búsqueda combinada por texto y evento, con paginación.
    @Transactional(readOnly = true)
    public Page<Turno> buscar(String texto, Long eventoId, Pageable pageable) {
        // Compruebo que el evento utilizado como filtro exista.
        if (eventoId != null && !eventos.existsById(eventoId)) {
            throw new RecursoNoEncontradoException("No existe el evento seleccionado.");
        }

        // Limpio el texto de búsqueda y convierto los espacios vacíos en null
        // para que no se aplique un filtro innecesario.
        if (texto != null) {
            texto = texto.trim();
            if (texto.isEmpty()) {
                texto = null;
            }
        }
        return repo.buscar(texto, eventoId, pageable);
    }

    // Recupero un turno completo a partir de su identificador.
    // Si no existe, lanzo una excepción.
    @Transactional(readOnly = true)
    public Turno obtener(Long id) {
        return repo.findCompletoByIdTurno(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe el turno solicitado."));
    }

    // Compruebo si todavía se pueden añadir turnos al evento.
    // El límite establecido en el proyecto es de 15.
    @Transactional(readOnly = true)
    public boolean puedeAgregarTurno(Long idEvento) {
        return repo.siguienteNumeroBase(idEvento) < 15;
    }

    // Creo un turno nuevo para el evento seleccionado.
    @Transactional
    public void guardar(TurnoFormulario f) {
        // Recupero el evento al que se va a asociar el nuevo turno.
        Evento evento = eventos.findById(f.id_evento()).orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento seleccionado."));

        // Averiguo cuál es el número más alto que tiene actualmente.
        int ultimoNumero = repo.siguienteNumeroBase(evento.getId_evento());

        // Compruebo de nuevo el límite para evitar superar los 15 turnos.
        if (ultimoNumero >= 15) {
            throw new IllegalArgumentException("Este evento ya tiene el máximo de 15 turnos.");
        }

        // Recupero los turnos anteriores ordenados de mayor a menor
        // para saber cuál es el último y calcular el siguiente horario.
        List<Turno> anteriores = repo.findUltimoPorNumero(evento.getId_evento());

        // Utilizo la duración configurada en el evento.
        // Si no está definida, utilizo la del último turno o 60 minutos.
        int duracion = evento.getDuracionTurno() != null ? evento.getDuracionTurno() : (anteriores.isEmpty() ? 60 : anteriores.get(0).getDuracion());

        evento.setDuracionTurno(duracion);

        // Si es el primer turno, comienza a la hora del evento.
        // Si ya existen otros, comienza cuando termina el último.
        LocalTime horaInicio = anteriores.isEmpty() ? evento.getHora() : anteriores.get(0).getHora_inicio().plusMinutes(duracion);

        Turno turno = new Turno();

        // Asigno al turno el evento, su número y el horario calculado.
        turno.setEvento(evento);
        turno.setNumero_turno(ultimoNumero + 1);
        turno.setHora_inicio(horaInicio);
        turno.setDuracion(duracion);

        // Los turnos nuevos empiezan con cero plazas y estado pendiente.
        turno.setPlazas(0);
        turno.setEstadoTurno(EstadoTurno.PENDIENTE);

        repo.save(turno);
    }

    // Actualizo los datos que se pueden modificar desde el formulario.
    @Transactional
    public void actualizar(Long id, TurnoFormulario f) {
        // El número, el evento, la hora y la duración se calculan automáticamente.
        // Por eso solamente modifico las plazas y el estado.
        Turno turno = obtener(id);
        turno.setPlazas(f.plazas());
        turno.setEstadoTurno(f.estadoTurno());
    }

    // Cambio el estado de un turno sin modificar el resto de sus datos.
    @Transactional
    public void cambiarEstado(Long id, EstadoTurno estado) {
        Turno t = obtener(id);
        t.setEstadoTurno(estado);
    }

    // Elimino un turno y reorganizo los restantes para que no queden
    // saltos en la numeración ni en los horarios.
    @Transactional
    public void eliminar(Long id) {
        // Recupero el turno que quiero eliminar.
        Turno eliminado = obtener(id);

        // No permito eliminarlo si tiene ventas asociadas.
        if (repo.tieneVentas(id)) {
            throw new TurnoNoEliminableException("No se puede eliminar el turno " + eliminado.getNumero_turno() + " porque tiene ventas asociadas. Elimina primero las ventas.");
        }

        // Guardo el identificador del evento antes de borrar el turno.
        Long idEvento = eliminado.getEvento().getId_evento();

        // Elimino el turno y fuerzo la ejecución de la operación en la base de datos.
        repo.delete(eliminado);
        repo.flush();

        // Recupero el evento para conocer su hora inicial y duración.
        Evento evento = eventos.findById(idEvento).orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento asociado."));

        // Vuelvo a recuperar los turnos que siguen perteneciendo al evento.
        List<Turno> restantes = repo.findByEvento_IdEventoOrderByNumeroTurnoAsc(idEvento);

        // Determino la duración que se utilizará para reorganizar los turnos.
        int duracion = evento.getDuracionTurno() != null ? evento.getDuracionTurno() : (restantes.isEmpty() ? 60 : restantes.get(0).getDuracion());

        // Reinicio la numeración y la hora desde los datos generales del evento.
        LocalTime hora = evento.getHora();
        int numero = 1;

        // Recorro los turnos restantes y actualizo su número y horario.
        for (Turno turno : restantes) {
            turno.setNumero_turno(numero++);
            turno.setHora_inicio(hora);
            turno.setDuracion(duracion);
            // Calculo la hora de inicio del siguiente turno.
            hora = hora.plusMinutes(duracion);
        }
    }
}