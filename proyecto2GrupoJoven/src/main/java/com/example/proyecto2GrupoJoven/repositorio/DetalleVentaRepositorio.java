package com.example.proyecto2GrupoJoven.repositorio;

import com.example.proyecto2GrupoJoven.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

// Este repositorio me permite realizar las operaciones habituales
// sobre los detalles de venta sin tener que escribir las consultas SQL.
// Utilizo DetalleVentaId porque la entidad tiene una clave primaria compuesta.
public interface DetalleVentaRepositorio extends JpaRepository<DetalleVenta, DetalleVentaId> {
}