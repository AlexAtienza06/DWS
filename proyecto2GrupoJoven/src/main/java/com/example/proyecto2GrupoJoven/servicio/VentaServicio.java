package com.example.proyecto2GrupoJoven.servicio;

import com.example.proyecto2GrupoJoven.model.*;
import com.example.proyecto2GrupoJoven.dto.*;
import com.example.proyecto2GrupoJoven.repositorio.*;
import com.example.proyecto2GrupoJoven.excepcion.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Servicio donde gestiono el registro, consulta y eliminación de las ventas.
@Service
public class VentaServicio {
    // Necesito estos repositorios para consultar las ventas,
    // los turnos, los productos y los eventos.
    private final VentaRepositorio ventas;
    private final TurnoRepositorio turnos;
    private final ProductoRepositorio productos;
    private final EventoRepositorio eventos;

    // Recibo todos los repositorios mediante el constructor.
    public VentaServicio(VentaRepositorio v, TurnoRepositorio t, ProductoRepositorio p, EventoRepositorio e) {
        ventas = v;
        turnos = t;
        productos = p;
        eventos = e;
    }

    // Recupero todas las ventas junto con sus relaciones para mostrarlas
    // correctamente en el listado.
    @Transactional(readOnly = true)
    public List<Venta> listar() {
        return ventas.findAllCompleto();
    }

    // Recupero los eventos disponibles para el formulario de ventas.
    @Transactional(readOnly = true)
    public List<Evento> listarEventos() {
        return eventos.findAllByOrderByFechaDesc();
    }

    // Recupero todos los productos para poder seleccionarlos en una venta.
    @Transactional(readOnly = true)
    public List<Producto> listarProductos() {
        return productos.findAll();
    }

    // Devuelvo los turnos que pertenecen al evento seleccionado.
    // Si no se recibe un identificador, devuelvo una lista vacía.
    @Transactional(readOnly = true)
    public List<Turno> listarTurnosPorEvento(Long idEvento) {
        if (idEvento == null) {
            return List.of();
        }

        return turnos.findByEvento_IdEventoOrderByNumeroTurnoAsc(idEvento);
    }

    // Registro una venta utilizando los datos recibidos desde el formulario.
    @Transactional
    public void guardar(VentaFormulario f) {
        // Recupero el turno seleccionado. Si no existe, lanzo una excepción.
        Turno t = turnos.findById(f.id_turno()).orElseThrow(() -> new RecursoNoEncontradoException("No existe el turno seleccionado."));

        // Hago lo mismo con el producto que se quiere vender.
        Producto p = productos.findById(f.id_producto()).orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto seleccionado."));

        // Compruebo que el turno pertenece realmente al evento indicado
        // en el formulario, para evitar asociar datos que no corresponden.
        if (!t.getEvento().getId_evento().equals(f.id_evento())) {
            throw new IllegalArgumentException("El turno seleccionado no pertenece al evento indicado.");
        }

        // Solo permito registrar ventas de productos que estén disponibles.
        if (p.getEstado() != EstadoProducto.DISPONIBLE) {
            throw new IllegalArgumentException("El producto no está disponible para la venta.");
        }

        // Creo la venta, la relaciono con el turno y guardo la fecha actual.
        Venta v = new Venta();
        v.setTurno(t);
        v.setFecha(LocalDateTime.now());

        // Creo el detalle de la venta con el producto, la cantidad
        // y el precio que tiene el producto en ese momento.
        DetalleVenta d = new DetalleVenta();
        d.setProducto(p);
        d.setCantidad(f.cantidad());
        d.setPrecio_unitario(p.getPrecio());

        // Añado el detalle a la venta. Este metodo también establece
        // la relación entre el detalle y la venta.
        v.agregarDetalle(d);

        // Guardo la venta. Los detalles se guardan también gracias
        // a la relación con cascade configurada en la entidad Venta.
        ventas.save(v);
    }

    // Recupero una venta completa mediante su identificador.
    // Si no existe, lanzo la excepción correspondiente.
    @Transactional(readOnly = true)
    public Venta obtener(Long id) {
        return ventas.findCompletaById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe la venta solicitada."));
    }

    // Elimino la venta después de comprobar que existe.
    // Sus detalles también se eliminan por la configuración de cascade.
    @Transactional
    public void eliminar(Long id) {
        ventas.delete(obtener(id));
    }
}