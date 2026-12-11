package com.example.proyecto2GrupoJoven.config;

import com.example.proyecto2GrupoJoven.model.*;
import com.example.proyecto2GrupoJoven.repositorio.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.*;
import java.math.*;
import java.util.*;

// Esta clase la utilizo para cargar algunos datos iniciales en la base de datos
// y así no tener que introducir todos los eventos y productos manualmente.
@Configuration
public class DatosIniciales {
    // Este metodo se ejecuta al arrancar la aplicación gracias a CommandLineRunner.
    // Recibo los repositorios que necesito para guardar los datos.
    @Bean
    CommandLineRunner cargarDatos(EventoRepositorio eventos, TurnoRepositorio turnos, ProductoRepositorio productos) {
        return args -> {
            // Compruebo si ya existen eventos para evitar duplicarlos
            // cada vez que inicio el proyecto.
            if (eventos.count() == 0) {
                // Creo el primer evento, que será una convivencia del Grupo Joven.
                Evento convivencia = new Evento();
                convivencia.setTitulo("Convivencia del Grupo Joven");
                convivencia.setFecha(LocalDate.of(2026, 12, 26));
                convivencia.setHora(LocalTime.of(18, 0));
                convivencia.setLugar("Ermita");
                convivencia.setDescripcion(
                        "Jornada de convivencia para reunir a los miembros " +
                                "del Grupo Joven y compartir una tarde de hermandad."
                );
                convivencia.setDuracionTurno(60);
                // Guardo el evento en la base de datos.
                eventos.save(convivencia);

                // Creo el evento de recogida de alimentos.
                Evento recogida = new Evento();
                recogida.setTitulo("Recogida de alimentos");
                recogida.setFecha(LocalDate.of(2027, 1, 12));
                recogida.setHora(LocalTime.of(9, 0));
                recogida.setLugar("Supermercado Lidl");
                recogida.setDescripcion(
                        "Recogida solidaria de alimentos para colaborar " +
                                "con las personas y familias más necesitadas."
                );
                recogida.setDuracionTurno(90);
                // Guardo el evento y recupero la entidad guardada
                // para poder relacionarla posteriormente con sus turnos.
                recogida = eventos.save(recogida);

                // Creo los 8 turnos de 90 minutos de la recogida de alimentos.
                // Empiezan a las 09:00 y se van generando de forma consecutiva.
                crearTurnos(recogida, LocalTime.of(9, 0), 8, 90, turnos);

                // Creo el evento para recoger los polares del Grupo Joven.
                Evento polares = new Evento();
                polares.setTitulo("Recogida de polares");
                polares.setFecha(LocalDate.of(2026, 12, 11));
                polares.setHora(LocalTime.of(17, 0));
                polares.setLugar("Ermita");
                polares.setDescripcion(
                        "Entrega y recogida de los polares oficiales " +
                                "del Grupo Joven por parte de sus miembros."
                );
                polares.setDuracionTurno(60);
                // Guardo el evento para poder crear sus turnos.
                polares = eventos.save(polares);

                // Genero 4 turnos de una hora, desde las 17:00 hasta las 21:00.
                crearTurnos(polares, LocalTime.of(17, 0), 4, 60, turnos);

                // Creo el evento relacionado con San Juan.
                Evento sanJuan = new Evento();
                sanJuan.setTitulo("San Juan");
                sanJuan.setFecha(LocalDate.of(2026, 12, 27));
                sanJuan.setHora(LocalTime.of(8, 0));
                sanJuan.setLugar("Ermita");
                sanJuan.setDescripcion(
                        "Jornada de colaboración y organización de los " +
                                "trabajos relacionados con la celebración de San Juan."
                );
                sanJuan.setDuracionTurno(60);
                // Guardo el evento y después creo todos sus turnos.
                sanJuan = eventos.save(sanJuan);

                // Genero 13 turnos de una hora, desde las 08:00 hasta las 21:00.
                crearTurnos(sanJuan, LocalTime.of(8, 0), 13, 60, turnos);
            }

            // Compruebo también si hay productos registrados.
            // Si no hay ninguno, cargo el catálogo inicial.
            if (productos.count() == 0) {
                // Utilizo una matriz de cadenas para guardar los datos
                // de cada producto: nombre, descripción y precio.
                String[][] listaProductos = {
                        {"Pulsera básica", "Pulsera básica del Grupo Joven", "1.00"},
                        {"Pulsera especial", "Pulsera especial conmemorativa", "1.00"},
                        {"Llavero 3D", "Llavero impreso en 3D del Grupo Joven", "2.00"},
                        {"Imán Cristo", "Imán con la imagen de Nuestro Padre Jesús Nazareno", "2.00"},
                        {"Imán Virgen", "Imán con la imagen de María Santísima", "2.00"},
                        {"Polar Grupo Joven", "Polar oficial del Grupo Joven", "30.00"},
                        {"Balconera", "Lona impermeable de 100 x 70 cm", "15.00"},
                        {"Bolsa de tela", "Bolsa reutilizable del Grupo Joven", "2.00"},
                        {"Ambientador", "Ambientador con el escudo de la Hermandad", "1.00"},
                        {"Medallita", "Medallita conmemorativa de la Hermandad", "3.00"},
                        {"Litofanía", "Litofanía con imagen de la Hermandad", "2.00"}
                };

                // Recorro todos los productos de la matriz y creo
                // un objeto Producto con los datos correspondientes.
                for (String[] datos : listaProductos) {
                    Producto p = new Producto();
                    p.setNombre(datos[0]);
                    p.setDescripcion(datos[1]);

                    // Convierto el precio de texto a BigDecimal
                    // para trabajar con cantidades monetarias.
                    p.setPrecio(new BigDecimal(datos[2]));
                    // Todos los productos se crean inicialmente como disponibles.
                    p.setEstado(EstadoProducto.DISPONIBLE);
                    // Guardo cada producto en la base de datos.
                    productos.save(p);
                }
            }
        };
    }

    // Este metodo me permite generar varios turnos automáticamente
    // sin tener que crear cada uno de ellos por separado.
    private void crearTurnos(Evento evento, LocalTime horaInicio, int cantidad, int duracion, TurnoRepositorio turnos) {
        // Repito el proceso tantas veces como turnos necesite crear.
        for (int i = 0; i < cantidad; i++) {
            Turno t = new Turno();
            // Relaciono cada turno con el evento al que pertenece.
            t.setEvento(evento);
            // Numéro los turnos empezando por el número 1.
            t.setNumero_turno(i + 1);
            // Calculo la hora de inicio sumando la duración correspondiente a cada turno respecto al primero.
            t.setHora_inicio(horaInicio.plusMinutes((long) i * duracion));
            // Establezco la duración y las plazas disponibles.
            t.setDuracion(duracion);
            t.setPlazas(8 + (i % 5));
            // Todos los turnos comienzan con estado pendiente.
            t.setEstadoTurno(EstadoTurno.PENDIENTE);
            // Guardo el turno creado.
            turnos.save(t);
        }
    }
}