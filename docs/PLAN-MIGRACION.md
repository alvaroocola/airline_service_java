# Plan: migrar `airline` a Java + Spring + MySQL

Base de estudio: apuntes de Spring (checkpoints 1 a 4). Origen: `airline` (NestJS y MongoDB). Destino: este repositorio.

## 1. Arquitectura: tu idea y las correcciones

Tu esquema es correcto en lo esencial. Esto es **Clean Architecture** (o hexagonal); *clean code* es otra cosa, el estilo del código dentro de cada clase. Ajustes:

| Tu idea | Ajuste | Motivo |
|---|---|---|
| `application`: usecases, services, dto, mapper | Un **caso de uso por acción**. `services` solo para lógica que comparten varios casos de uso. | Si hay `ProductService` y además `CreateProduct`, `GetProduct`…, uno de los dos sobra. |
| `domain`: constants, entities, ports | Correcto. Añade `exceptions`. El dominio **no importa Spring ni JPA**. | Es la regla que define la arquitectura. |
| Entidades en `domain` | Las del dominio son clases Java puras. Las `@Entity` van en `infrastructure/persistence`, con un mapper entre ambas. | `@Entity` es un detalle de la base de datos. |
| `infrastructure`: persistence, presentation, adapters | Correcto. `presentation` = controladores y manejo de errores; `persistence` = JPA; `adapters` = lo externo que no es la base (pasarela de pago, reloj, tokens). | |

**La dirección de las dependencias:** `infrastructure → application → domain`, nunca al revés.

Concesión práctica: en `application` se permiten `@Service` y `@Transactional`.

```
com.airline
├── AirlineApplication.java
├── flight/            ← mismo reparto en booking/ y payment/
│   ├── domain/        constants · entities · exceptions · ports
│   ├── application/   usecases · services · dto · mapper
│   └── infrastructure/
│       ├── persistence/   entity · repository · adapter
│       ├── presentation/  controller · request
│       └── adapters/
└── shared/            manejo de errores, configuración, auditoría
```

## 2. Qué se migra

**Una sola aplicación Spring Boot con tres módulos** (`flight`, `booking`, `payment`) en lugar de tres microservicios. Los módulos se hablan solo por puertos (interfaces), así que se podrían separar después. El checkpoint no cubre microservicios ni mensajería.

| Original | En Java |
|---|---|
| NestJS, MongoDB | Spring Boot 4.2, Java 17, Spring Data JPA, MySQL 8 |
| Mensajes por Redis | Llamadas por puertos entre módulos |
| Pasajeros dentro del documento del ticket | `Ticket 1—N Passenger` (cascade, orphanRemoval) |
| Vuelo referenciado por id | `Flight 1—N Ticket` |
| Índice único parcial vuelo+asiento | Tabla de asientos reservados con clave única; al cancelar se libera |
| Outbox y relevo de reintentos | No hace falta: con una sola base, la transacción lo garantiza. Te lo explicaré en el README |

**Se conserva:** las mismas rutas, formas de JSON, códigos HTTP, validaciones y reglas (precio calculado en el servidor, tarifa club, cargo por asiento, asiento único, token de tarjeta de un solo uso, pago simulado, cancelación con reembolso, expiración de reservas pendientes, código de reserva, paginación).

**No se migra:** `user-service` (fuera de uso en el original), métricas, límite de peticiones y arrendamiento entre réplicas.

**Base de datos:** una nueva, `airline_java`, en MySQL 8 (puerto 3306). La contraseña se lee de una variable de entorno o de un archivo local ignorado por Git.

## 3. Conceptos del checkpoint y dónde los verás

| Tema | En el proyecto |
|---|---|
| Interfaces, `@Primary`, `@Qualifier` | Puertos; pasarela de pago con dos implementaciones |
| `@Bean`, `@Configuration`, scopes | Reloj y generador de códigos |
| REST, `@PathVariable`, `@RequestParam` | Controladores |
| `@RestControllerAdvice`, excepciones propias | Errores 400, 402, 404, 409 |
| JPA, consultas derivadas, JPQL, auditoría | Repositorios |
| `@Transactional`, rollback | Reservar y cancelar |
| Relaciones, N+1, `join fetch`, `@EntityGraph` | Tickets con pasajeros |
| DTO `record`, mappers | Entrada y salida de la API |
| Streams, lambdas, `Optional`, `reduce` | Precios, asientos, consultas |
| `@Valid` y una anotación propia | Validación de tarjeta y asientos |
| `enum`, `equals`/`hashCode`, `BigDecimal.compareTo` | Estados e importes |
| `List`, `Set`, `Map`, genéricos | Ocupación de asientos, respuesta paginada |
| JUnit y Mockito | Pruebas de casos de uso |

Spring Security queda fuera: el proyecto original no tiene inicio de sesión.

## 4. Fases

| # | Fase | Se da por buena cuando |
|---|---|---|
| 1 | Esqueleto, conexión a MySQL, errores comunes | La aplicación arranca y `/health` responde |
| 2 | Módulo `flight` | Crear, generar, buscar y cotizar, con pruebas |
| 3 | Módulo `payment` | Tokenizar, cobrar y reembolsar, con pruebas |
| 4 | Módulo `booking` | Reservar, cancelar y consultar; dos reservas simultáneas del mismo asiento dan una sola |
| 5 | Validación contra el original | El frontend (`airline_app_angular`) apunta a Java y pasan sus 25 pruebas de Playwright |
| 6 | `TAREA.md` y README | La tarea se puede resolver sin mirar el código |

La fase 5 es la prueba de que la lógica es la misma, no solo parecida.

## 5. Cuánto cabe en una entrevista de 1 hora

El proyecto completo no cabe. Estimo que entra entre un 15 y un 20 %: **un flujo vertical**.

**Ejercicio más probable: «reserva de asientos»** (unos 50 min de código y 10 de preguntas)

| Minutos | Qué |
|---|---|
| 5 | Aclarar requisitos y modelo |
| 10 | Entidades `Flight` y `Ticket` con su relación |
| 10 | Repositorios y DTO `record` con `@Valid` |
| 15 | `ReservarUseCase`: precio en el servidor, asiento ocupado, `@Transactional` |
| 10 | Controlador y `@RestControllerAdvice` |
| 10 | Preguntas: inyección, N+1, rollback, `equals`/`hashCode`, concurrencia |

En una hora normalmente **no** piden: separar entidades de dominio y JPA, pagos con token, reembolsos ni todas las pruebas. Saber explicarlo sí suma.

Otras opciones más cortas: CRUD de vuelos con búsqueda por ruta y fecha, o solo la regla de precios con Streams y sus pruebas.

## 6. La tarea (`docs/TAREA.md`)

Enunciado, reglas de negocio, modelo de datos, contrato de la API con ejemplos, casos de prueba para validar tu solución y una versión recortada para practicar en 1 hora. Sin código de la solución.
