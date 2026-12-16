# airline_service_java (Java + Spring)

Migración de `airline` (NestJS + MongoDB) a Java 17, Spring Boot 4.2 y MySQL 8, con las mismas rutas, reglas y mensajes por Redis. Es la **solución de referencia**: intenta primero [docs/TAREA.md](docs/TAREA.md).

## Servicios

| Servicio | Puerto | Hace |
|---|---|---|
| `flight-service` | 3013 | Vuelos, tarifas y asientos libres |
| `ticket-service` | 3011 | Reservas, cancelación, reembolsos |
| `payment-service` | 3012 | Tokeniza tarjetas, cobra y reembolsa (simulado) |
| `user-service` | 3014 | Usuarios, en memoria como en el original |
| `common` | – | Errores, mensajería, límite de peticiones, seguridad |

## Arrancar

```bash
cp application-local.properties.example application-local.properties   # pon tu clave de MySQL
docker compose up -d redis
./start.sh          # compila y arranca los cuatro; logs en ./logs     (./stop.sh para parar)

curl -X POST localhost:3013/flights/generate -H 'content-type: application/json' \
     -d '{"minFlights":2,"maxFlights":4,"months":1}'
```

La base `airline_java` y sus tablas se crean solas (`ddl-auto=update`). Todo en Docker, con su propio MySQL: `docker compose --profile full up -d --build`.

**Con el frontend** ([airline_app_angular](https://github.com/alvaroocola/airline_app_angular), clonado al lado de este repositorio):

```bash
FLIGHT_SERVICE_URL=http://127.0.0.1:3013 TICKET_SERVICE_URL=http://127.0.0.1:3011 \
PAYMENT_SERVICE_URL=http://127.0.0.1:3012 npm run dev
```

## Pruebas

`./mvnw install` corre las unitarias (JUnit y Mockito) y una de integración de `user-service`. La equivalencia con el original se comprobó con las 25 pruebas de Playwright del frontend (la versión Next.js y la de Angular) apuntando a estos servicios (hay que subir los límites: `RATE_LIMIT_PER_MIN`, `RESERVE_LIMIT_PER_MIN`, `TOKENIZE_LIMIT_PER_MIN`).

## Arquitectura

`infrastructure → application → domain`. El dominio no importa Spring ni JPA.

```
<servicio>/src/main/java/com/airline/<servicio>/
├── domain/          constants · entities · exceptions · ports · services (reglas puras)
├── application/     usecases (uno por acción) · services (compartidos) · dto · mapper
└── infrastructure/  persistence (entity, repository, adapter) · presentation · adapters
```

Además de lo que pediste hay `domain/services`, para reglas como la de precios que no pertenecen a una sola entidad. `user-service` solo tiene las carpetas que necesita.

## Dónde ver cada tema del checkpoint

| Tema | Archivo |
|---|---|
| Inyección por constructor e interfaces | `ReserveTicket`, puertos en `ticket/domain/ports` |
| `@Primary` y `@Qualifier` | `payment/.../ApprovalConfig` |
| `@Bean` y `@Configuration` | `common/config/WebConfig`, `BackgroundConfig` |
| Singleton y estado compartido | `RateLimitFilter`, `InventorySync` (`AtomicBoolean`), `InMemoryUserRepository` |
| REST, `@PathVariable`, `@RequestParam` | `FlightController`, `TicketController` |
| `@RestControllerAdvice` y excepciones propias | `TicketExceptionHandler`, `GlobalExceptionHandler` |
| Consultas derivadas y JPQL | `SpringDataFlightRepository`, `SpringDataTicketRepository` |
| Auditoría | `FlightJpaEntity`, `JpaAuditingConfig` |
| Transacciones y cuándo no usarlas | `ProcessPayment`, `ChangeFlightSeats`, comentario de `ReserveTicket`, `JpaTicketRepository.createPending` |
| Relaciones, cascada, `orphanRemoval`, N+1 | `TicketJpaEntity` (usa `@BatchSize`; prueba a cambiarlo por `join fetch` o `@EntityGraph`) |
| DTO `record` y mappers | carpetas `dto` y `mapper` |
| Streams, `Optional`, `Collectors.toMap` | `GetPassengerBookings`, `FlightScheduleGenerator` |
| `@Valid` y anotaciones propias | `ReserveRequest`, `LuhnValid`, `NotExpired`, `StrongPassword` |
| Reflexión y anotaciones leídas en ejecución | `MessagePattern` y `RedisMessageServer` |
| `enum`, `equals`/`hashCode`, genéricos | `TicketStatus`, `Flight`, `PageResult<T>` |
| `BigDecimal.compareTo` | `FlightDomainTest`, `ReserveTicket.priceFor` |
| Concurrencia | `ticket_seats` (clave única), `RedisMessageClient` (`CompletableFuture`) |
| Spring Security | `common/config/SecurityConfig`, `BCryptPasswordHasher` |
| Mockito | `ReserveTicketTest` |

## Diferencias con el original

| Original | Aquí | Motivo |
|---|---|---|
| Índice único parcial de Mongo | Tabla `ticket_seats` con `active` `true`/`NULL` | MySQL no tiene índices parciales |
| Pasajeros dentro del documento | Tablas `passengers` y `ticket_seats` | Modelo relacional |
| TTL de Mongo para tokens | Comprobación de fecha y borrado cada minuto | |
| `$set` por campo | `@DynamicUpdate` en el ticket | Sin él, dos escrituras simultáneas se pisan (pasó con asientos y reembolso) |
| Código repetido en cada servicio | Módulo `common` | |
| `user-service` sin validación activa | Valida de verdad y guarda la contraseña con BCrypt | El original declara las reglas pero no las aplica |
| Mensajes de validación en inglés | En el idioma del sistema o de `Accept-Language` | Bean Validation |

No hay login: el original no lo tiene. Spring Security está configurado con todo público; ahí es donde añadirás las reglas cuando llegues a ese tema.
