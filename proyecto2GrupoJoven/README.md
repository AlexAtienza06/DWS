# Proyecto 2 - Gestión del Grupo Joven

Aplicación web para gestionar la actividad del Grupo Joven de una Hermandad. Permite organizar eventos y sus turnos,
mantener un catálogo de productos y registrar las ventas realizadas durante los turnos.

## 1. Dominio, entidades y relaciones

El dominio representa la organización de actividades del Grupo Joven y la gestión de las ventas asociadas.

| Entidad        | Descripción                                                                                                       | Relaciones principales                                                                                              |
|----------------|-------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------|
| `Evento`       | Actividad organizada por el Grupo Joven. Guarda título, fecha, hora, lugar, descripción y duración de los turnos. | Un evento puede tener varios turnos (1:N).                                                                          |
| `Turno`        | Franja o turno de participación de un evento. Guarda número, hora de inicio, duración, plazas y estado.           | Pertenece a un evento (N:1) y puede tener varias ventas (1:N).                                                      |
| `Producto`     | Artículo que se puede vender. Guarda nombre, descripción, precio y estado.                                        | Puede aparecer en los detalles de distintas ventas.                                                                 |
| `Venta`        | Venta realizada en un turno y registrada con su fecha.                                                            | Pertenece a un turno (N:1) y contiene varios detalles de venta (1:N).                                               |
| `DetalleVenta` | Línea de una venta. Guarda el producto, la cantidad y el precio unitario aplicado.                                | Relaciona una venta con un producto. Tiene una clave compuesta formada por los identificadores de venta y producto. |

Relaciones principales:

```text
Evento 1 ───── N Turno 1 ───── N Venta 1 ───── N DetalleVenta N ───── 1 Producto
```

`DetalleVenta` resuelve la relación N:M entre `Venta` y `Producto`, almacenando además la cantidad y el precio unitario
de cada producto incluido en la venta.

## 2. Base de datos y configuración

La aplicación utiliza MySQL. El script `database/grupo_joven.sql` crea la base de datos vacía `grupoJoven` con
codificación `utf8mb4` y la selecciona. No crea las tablas: estas se generan o actualizan al iniciar la aplicación
mediante Hibernate, configurado con `spring.jpa.hibernate.ddl-auto=update`.

### Crear la base de datos

Con el servidor MySQL iniciado, ejecutar desde la raíz del proyecto:

```bash
mysql -u root -p < database/grupo_joven.sql
```

El comando solicitará la contraseña del usuario `root`. También se puede ejecutar el contenido del archivo
`database/grupo_joven.sql` desde un cliente gráfico de MySQL.

### Configurar las variables de entorno

La conexión se configura en `src/main/resources/application.properties` mediante estas variables:

- `DB_URL`: URL JDBC de la base de datos.
- `DB_USERNAME`: usuario de MySQL.
- `DB_PASSWORD`: contraseña de ese usuario.

Ejemplo para una base de datos local:

```text
DB_URL=jdbc:mysql://localhost:3306/grupoJoven
DB_USERNAME=root
DB_PASSWORD=tu_contraseña
```

En **PowerShell de Windows**, se pueden definir para la sesión actual así:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/grupoJoven"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="tu_contraseña"
```

En **Linux o macOS**:

```bash
export DB_URL="jdbc:mysql://localhost:3306/grupoJoven"
export DB_USERNAME="root"
export DB_PASSWORD="tu_contraseña"
```

La URL también tiene como valor predeterminado `jdbc:mysql://localhost:3306/grupoJoven`, pero `DB_USERNAME` y
`DB_PASSWORD` deben estar definidos. Hay que sustituir el usuario y la contraseña de ejemplo por las credenciales reales
del servidor. No se deben subir credenciales reales al repositorio.

### Arrancar la aplicación

Con Java 23 y el servidor MySQL disponibles, ejecutar desde la raíz del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`. Al arrancar por primera vez, Hibernate creará las tablas
correspondientes a las entidades.

## 3. Rutas principales y capas de la aplicación

### Rutas principales

| Ruta                           | Método | Función                                                                                               |
|--------------------------------|--------|-------------------------------------------------------------------------------------------------------|
| `/`                            | GET    | Redirige al listado de eventos.                                                                       |
| `/eventos`                     | GET    | Lista eventos; admite búsqueda, ordenación y paginación.                                              |
| `/eventos/nuevo`               | GET    | Muestra el formulario de alta de evento.                                                              |
| `/eventos`                     | POST   | Crea un evento validando sus datos.                                                                   |
| `/eventos/{id}/editar`         | GET    | Muestra el formulario de edición.                                                                     |
| `/eventos/{id}`                | POST   | Actualiza un evento.                                                                                  |
| `/eventos/{id}/eliminar`       | POST   | Elimina un evento.                                                                                    |
| `/turnos`                      | GET    | Lista turnos y permite filtrar por texto y evento, ordenar y paginar.                                 |
| `/turnos/nuevo`                | GET    | Muestra el formulario de alta de turno.                                                               |
| `/turnos`                      | POST   | Crea un turno.                                                                                        |
| `/turnos/{id}/editar`          | GET    | Muestra el formulario de edición de turno.                                                            |
| `/turnos/{id}`                 | POST   | Actualiza un turno.                                                                                   |
| `/turnos/{id}/estado`          | POST   | Cambia el estado de un turno.                                                                         |
| `/turnos/{id}/eliminar`        | POST   | Elimina un turno.                                                                                     |
| `/productos`                   | GET    | Lista productos; admite búsqueda, ordenación y paginación.                                            |
| `/productos/nuevo`             | GET    | Muestra el formulario de alta de producto.                                                            |
| `/productos`                   | POST   | Crea un producto.                                                                                     |
| `/productos/{id}/editar`       | GET    | Muestra el formulario de edición de producto.                                                         |
| `/productos/{id}`              | POST   | Actualiza un producto.                                                                                |
| `/productos/{id}/estado`       | POST   | Cambia el estado de un producto.                                                                      |
| `/productos/{id}/eliminar`     | POST   | Elimina un producto.                                                                                  |
| `/ventas`                      | GET    | Muestra el listado de ventas.                                                                         |
| `/ventas/nueva`                | GET    | Muestra el formulario de creación de venta.                                                           |
| `/ventas/turnos?idEvento={id}` | GET    | Devuelve los turnos del evento seleccionado en formato JSON para el selector dinámico del formulario. |
| `/ventas`                      | POST   | Registra una venta con sus detalles.                                                                  |
| `/ventas/{id}/eliminar`        | POST   | Elimina una venta.                                                                                    |

Las rutas de modificación y borrado utilizan POST en los formularios de esta aplicación.

### Capas y tecnologías

- **Presentación:** plantillas HTML con Thymeleaf y estilos CSS. Los controladores reciben las peticiones y devuelven
  las vistas o, en el caso de `/ventas/turnos`, datos JSON. El formulario de ventas utiliza JavaScript y `fetch` para
  cargar los turnos del evento seleccionado.
- **Controladores (`controlador`):** Spring MVC. Atienden las rutas, reciben los datos de los formularios, ejecutan la
  validación y coordinan la respuesta que se muestra al usuario.
- **DTO y formularios (`dto`):** objetos que transportan los datos entre los formularios y la aplicación, evitando
  utilizar directamente las entidades como modelos de entrada.
- **Servicios (`servicio`):** contienen la lógica de negocio, las comprobaciones y las operaciones de alta, consulta,
  modificación y borrado. Utilizan `@Transactional` para delimitar las operaciones que acceden a los datos.
- **Persistencia (`repositorio`):** interfaces basadas en Spring Data JPA y `JpaRepository`. Incluyen consultas
  derivadas y consultas JPQL mediante `@Query` cuando se necesitan búsquedas o recuperaciones específicas.
- **Modelo (`model`):** entidades JPA que representan las tablas y sus relaciones. Hibernate implementa el mapeo
  objeto-relacional y genera/actualiza el esquema según la configuración.
- **Validación y errores:** Jakarta Bean Validation comprueba los datos recibidos. El manejador global de excepciones
  centraliza respuestas como recurso no encontrado (404) y conflicto de integridad (409).

Tecnologías de acceso a datos: **MySQL** como sistema gestor de base de datos, **MySQL Connector/J** como controlador
JDBC, **Jakarta Persistence (JPA)** como especificación de persistencia, **Hibernate** como implementación ORM y
**Spring Data JPA** para los repositorios.

## 4. Checklist de depuración y comprobación

En el código fuente hay listas de comprobación manuales en los controladores, servicios, repositorios y el manejador
global de excepciones. En la copia del proyecto utilizada para preparar este README, esos elementos aparecen sin marcar
(`[ ]`). Por tanto, se indican aquí como pruebas pendientes de confirmar, no como pruebas ya superadas. Marca cada
casilla únicamente después de realizar la comprobación.

### Eventos

- [X] Alta y edición con validación.
- [X] Búsqueda/filtros, ordenación y paginación conservan los parámetros.
- [X] El borrado se realiza mediante POST.
- [X] Un identificador inexistente produce respuesta 404 y los conflictos de integridad producen 409.
- [X] Comprobar con puntos de interrupción la actualización de fecha/hora y la eliminación.
- [X] Revisar las consultas SQL generadas por Hibernate y las consultas de listado/ordenación.

### Turnos

- [X] Funcionan conjuntamente los filtros disponibles.
- [X] La ordenación y la paginación conservan los filtros aplicados.
- [X] Los errores de validación mantienen los selectores y sus opciones.
- [X] El cambio de estado se realiza mediante POST y persiste tras reiniciar la aplicación.
- [X] Se impide superar el máximo de 15 turnos por evento.
- [X] Se comprueba la respuesta 409 al intentar eliminar un turno con ventas asociadas.
- [X] Se comprueba la carga de relaciones LAZY sin excepciones y se revisa el SQL generado.

### Productos

- [X] Funciona la búsqueda parcial por nombre.
- [X] Funcionan la ordenación y la paginación.
- [X] Los errores de validación conservan los datos introducidos.
- [X] El cambio de estado se realiza mediante POST y es transaccional.
- [X] El alta y la edición permanecen guardadas después de reiniciar la aplicación.
- [X] Se revisan las consultas SQL de búsqueda y paginación.
- [X] El borrado se realiza mediante POST.

### Ventas

- [X] El selector de turnos muestra los turnos correspondientes al evento seleccionado.
- [X] La validación conserva las selecciones del formulario.
- [X] Se comprueba que el turno seleccionado pertenece al evento indicado.
- [X] Se impide vender productos que no estén disponibles.
- [X] Se guardan los detalles de venta y el precio unitario aplicado.
- [X] Se revisan las consultas SQL y las recuperaciones con `fetch join` para comprobar que no se producen consultas
  N+1.
- [X] El alta y el borrado de ventas funcionan mediante POST.

### Respuestas HTTP y seguridad de las vistas

- [X] Un recurso inexistente devuelve 404.
- [X] Los conflictos de integridad referencial devuelven 409.
- [X] Los mensajes mostrados en las plantillas se escapan mediante `th:text`.