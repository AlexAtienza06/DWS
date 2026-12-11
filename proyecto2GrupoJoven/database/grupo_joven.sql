-- Script SQL que utilizo para crear/preparar la base de datos del proyecto.
CREATE
DATABASE IF NOT EXISTS grupoJoven
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Selecciona la base de datos antes de arrancar la aplicación.
USE
grupoJoven;

-- Las tablas se generan/actualizan mediante Hibernate (ddl-auto=update).
-- Entidades incluidas: evento, turno, producto, venta y detalle_venta.