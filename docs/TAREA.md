# Tarea: sistema de reservas de vuelos en Java y Spring

Construye el backend de una aerolínea. **No abras el código de este repositorio hasta terminar cada nivel**; úsalo solo para comparar.

## 1. Requisitos técnicos

- Java 17, Spring Boot, Maven, Spring Data JPA, MySQL 8 (usa una base nueva, por ejemplo `airline_tarea`).
- Capas: `domain` (constants, entities, exceptions, ports), `application` (usecases, services, dto, mapper), `infrastructure` (persistence, presentation, adapters).
- El dominio no importa Spring ni JPA. Dependencias siempre hacia dentro y por interfaz, inyectadas por constructor.
- Importes con `BigDecimal`. Estados con `enum`. DTO con `record`. La entidad JPA nunca sale por la API.
- Pruebas con JUnit y Mockito.

## 2. Niveles

| Nivel | Contenido | Temas |
|---|---|---|
| 1 | Una sola aplicación: vuelos (crear, buscar, consultar) | Capas, REST, `@Valid`, errores |
| 2 | Reservas con pago simulado dentro de la misma aplicación | Relaciones, transacciones, excepciones propias |
| 3 | Token de tarjeta, cancelación, reembolso, consulta por pasajero, paginación | Streams, `Optional`, N+1 |
| 4 | Separar en `flight`, `ticket`, `payment` y `user`, comunicados por Redis | Puertos, concurrencia, reintentos |
| 5 | Límite de peticiones, métricas, Spring Security, Docker | Filtros, configuración |

## 3. Modelo de datos

**Flight:** id, flightNumber, departureAirport, arrivalAirport (IATA, 3 letras), departureTime, arrivalTime, aircraftType, gate, terminal, status (`Scheduled`…), duration (horas), numberOfSeats, availableSeats, farePEN.
No puede repetirse `(flightNumber, departureTime)`.

**Ticket:** id, bookingCode (único), flightId, price, paymentMethod, paymentStatus (`Pending`, `Completed`, `Refunded`, `Unrefundable`), status (`Pending`, `Booked`, `Canceled`), class, baggageAllowance, createdAt, updatedAt.
Un ticket tiene **N pasajeros** (name, lastName, document, typeOfDocument) y **N asientos**, en el mismo orden.

**Payment:** id, ticketId, price, currency, paymentMethod, paymentStatus (`COMPLETED`, `FAILED`, `REFUNDED`), cardLast4, cardBrand, cardName, fechas. Nunca el número de tarjeta.

**CardToken:** token (48 hexadecimales), cardLast4, cardBrand, cardName, approved, used, createdAt.

**User:** id (UUID), name, lastName, address, phone, email, country, passport, contraseña con hash, numberFlights (0), hasFlight (false), status (`INACTIVE`). Puede vivir en memoria.

Aeropuertos fijos: `LHR`, `JFK`, `LIM` (tipo International) y `CUZ` (Domestic). Ciudades: London, New York, Lima, Cusco, con su zona horaria.
Aviones: A320 (180), Boeing 737 (160), Embraer E190 (100), A330 (300), Boeing 777 (350).

## 4. Reglas de negocio

**Precios (solo el servidor los calcula)**
1. Base por ruta: 100 USD si **ambos** aeropuertos son Domestic; si no, 300 USD. Cambio: 1 USD = 3.7 PEN.
2. Cada vuelo del mismo día y ruta sube 3.5 % respecto al anterior: `base × (1 + 0.035 × posición)`, con posición 0, 1, 2…
3. Tarifa `club`: 30 % de descuento.
4. Total de una reserva = `tarifa × pasajeros + 37 × asientos`, con dos decimales.
5. Si el cliente envía `price`, solo se compara: si difiere en más de 0.005 se rechaza y no se cobra.

*Comprobaciones:* LIM→CUZ posición 0 = 1110.00; posición 1 = 1148.85; club de 1110 = 777.00.

**Reserva**
1. Tantos asientos como pasajeros y sin repetidos.
2. El vuelo existe, está `Scheduled` y no ha salido.
3. Ningún asiento está tomado. **Dos peticiones simultáneas del mismo asiento: solo una gana** (la base de datos debe garantizarlo).
4. Se crea el ticket `Pending`, se cobra, y pasa a `Booked` / `Completed`.
5. Si el pago se rechaza o el servicio no responde (8 s), el ticket queda `Canceled` y sus asientos libres.
6. Se descuentan los asientos libres del vuelo. Repetir el aviso no descuenta dos veces.
7. Un `Pending` de más de 10 minutos se cancela solo.
8. El código de reserva tiene 8 caracteres de `ABCDEFGHJKMNPQRSTUVWXYZ23456789`.

**Cancelación:** pasa a `Canceled`, libera asientos, devuelve los libres al vuelo y, si estaba pagado, reembolsa. Si el reembolso falla, se cancela igual y se reintenta. Cancelar dos veces no hace nada más. Reembolsar es idempotente.

**Tarjetas:** número de 12 a 19 dígitos que cumpla Luhn (se ignoran espacios y guiones), titular de hasta 60 caracteres, vencimiento `M/YYYY` no vencido. El token sirve **una sola vez** y caduca a los 15 minutos. Las tarjetas terminadas en `0002` se rechazan; el resto se aprueba (sin azar). Marca: `4` visa; `51-55` o `22-27` mastercard; `34`/`37` amex; otra `other`.

**Generación de vuelos:** si ya hay vuelos, no genera. Para cada par de aeropuertos distintos, entre `minFlights` y `maxFlights` por día durante `months × 30` días, a una hora al azar. Duración: rutas cortas (LIM-CUZ, CUZ-LIM, JFK-LHR) 1-3 h; medias (LIM-JFK, LHR-JFK, CUZ-LHR) 3-7 h; el resto 7-15 h.

## 5. API

| Método y ruta | Éxito | Errores |
|---|---|---|
| `GET /flights/departure` | 200 lista de aeropuertos (airportCode, name, city, country, timeZone, airportType) | |
| `GET /flights/available?departureAirport&arrivalAirport&startDate&endDate` | 200 programados con asientos libres, por hora; añade farePEN, clubFarePEN, seatFeePEN | 400 |
| `GET /flights/get/{id}` | 200 vuelo | 400 id inválido, 404 |
| `POST /flights` | 201 vuelo | 400 |
| `POST /flights/generate` | 201 `{status, message, data:{numberOfFlights}, httpStatus:200}` | 400 |
| `POST /payments/tokens` | 201 `{token, cardLast4, cardBrand}` | 400, 429 |
| `GET /payments/{id}` | 200 pago | 400, 404 |
| `POST /tickets/reserve` | 201 `{status:true, message:"Booked successfully", data:{ticket}, httpStatus:200}` | ver abajo |
| `POST /tickets/{id}/cancel` | 200 ticket; si estaba pagado añade `refundPending` | 400, 404 |
| `GET /tickets/{id}` | 200 ticket | 400, 404 |
| `GET /tickets/all?page&limit` | 200 lista (50 por defecto, máx. 200), recientes primero; total en `X-Total-Count` | 400 |
| `GET /tickets/seats/{flightId}` | 200 `["A1","B2"]` | 400 |
| `GET /tickets/passenger/{document}` | 200 `{flights, passenger, seats, bookings[]}` | 400, 404 |
| `POST /users`, `GET /users/{uuid}` | 201 / 200 usuario sin contraseña | 400, 404 |
| `GET /health` | 200 `{"status":"ok"}` | |

`bookings[]`: ticketId, bookingCode, flightId, status, seat (la del pasajero consultado), createdAt, flight.

Petición de reserva:

```json
{
  "flightId": "24 caracteres hexadecimales",
  "passengers": [{ "name": "Ana", "lastName": "Diaz", "document": "12345678", "typeOfDocument": "DNI" }],
  "seats": ["A12"],
  "fare": "normal",
  "price": 1147.00,
  "paymentMethod": "credit",
  "cardToken": "48 caracteres hexadecimales",
  "email": "ana@example.com",
  "class": "Economy",
  "baggageAllowance": 50
}
```

`price` y `fare` son opcionales. Cada asiento cumple `^[A-Z]\d{1,3}$` y cada documento es alfanumérico. Estado y fechas enviados por el cliente se ignoran.

### Errores de la reserva

Todos los errores: `{ "status": false, "message": ..., "error": ..., "httpStatus": n }`. En la reserva, `message` es un texto fijo que el frontend usa para distinguirlos.

| Código | `message` |
|---|---|
| 400 | lista de errores de validación, o `Invalid booking` |
| 402 | `Payment declined` |
| 404 | `Flight not found` |
| 409 | `Seats not available`, `Price changed`, `Flight not available` |
| 503 | `Payment unavailable`, `Flight service unavailable` |

La validación devuelve **todos** los campos inválidos a la vez. Un error inesperado da 500 sin mostrar la traza.

## 6. Nivel 4: mensajes por Redis

Petición/respuesta sobre pub/sub: se publica `{pattern, data, id}` en el canal `pattern`; la respuesta llega a `pattern.reply` como `{id, response, isDisposed}`.

| Patrón | De → a | `data` | `response` |
|---|---|---|---|
| `FlightQuote` | ticket → flight | `{flightId}` | tarifas, status, departureTime, availableSeats; `null` si no existe |
| `TicketReserved` | ticket → payment | `{ticketId, price, currency, paymentMethod, cardToken}` | `httpStatus` 200, 402 o 500 |
| `TicketRefund` | ticket → payment | `{ticketId}` | 200, 404 o 500 |
| `TicketBooked` / `TicketCanceled` | ticket → flight | `{ticketId, id: flightId, amount}` | `{result: applied\|duplicate\|rejected}` |
| `PassengerTickets` | ticket → flight | `{flights: [ids]}` | `{httpStatus, data: [vuelos]}` |

Preguntas que tu diseño debe responder:
- ¿Qué pasa si flight-service está caído justo después de cobrar? (pista: deja pendiente el aviso en el propio ticket y reintenta)
- ¿Qué pasa si el relevo y el reembolso escriben el mismo ticket a la vez?
- ¿Por qué el caso de uso de reserva no debe ser una sola transacción?

## 7. Casos para validar tu solución

1. Reservar 1 pasajero en LIM→CUZ posición 0 cobra 1147.00.
2. Enviar `price: 1` responde 409 `Price changed` y no crea ticket.
3. Reservar el mismo asiento otra vez responde 409.
4. Lanzar 6 reservas simultáneas del mismo asiento: exactamente un 201.
5. Tarjeta `4000000000000002`: 402 y el asiento queda libre.
6. Usar un token dos veces: la segunda se rechaza.
7. Tras reservar, `availableSeats` baja en 1; tras cancelar, vuelve.
8. Cancelar una reserva pagada deja `paymentStatus: Refunded` también al consultarla después.
9. Ninguna tabla ni log contiene un número de tarjeta.
10. `POST /tickets/reserve` con `{}` devuelve todos los campos que faltan.

**Prueba final (opcional):** apunta el frontend (`airline_app_angular`) a tu backend (`FLIGHT_SERVICE_URL`, `TICKET_SERVICE_URL`, `PAYMENT_SERVICE_URL`) y ejecuta `npx playwright test`. Son 25 escenarios.

## 8. Versión de entrevista (1 hora, cronometrada)

> Una aerolínea quiere reservar asientos. Implementa `POST /flights`, `POST /reservations` y `GET /reservations/{id}`. Un vuelo tiene precio base y capacidad. Una reserva tiene uno o más pasajeros, cada uno con su asiento. El total lo calcula el servidor (precio × pasajeros). No se puede reservar un asiento ocupado ni un vuelo que ya salió. Incluye validación, manejo de errores y al menos dos pruebas del servicio.

| Minutos | Meta |
|---|---|
| 0-5 | Preguntas y modelo en papel |
| 5-25 | Entidades, repositorios, DTO con `@Valid` |
| 25-40 | Caso de uso con `@Transactional` |
| 40-50 | Controlador y `@RestControllerAdvice` |
| 50-60 | Pruebas y explicación |

Deja fuera Redis, tokens y separación entre entidades de dominio y JPA; menciona de palabra cómo los añadirías.

Prepárate para explicar: por qué depender de interfaces, qué hace `@Transactional` ante excepciones checked y unchecked, qué es N+1, por qué sobrescribir `hashCode` junto a `equals` y cómo evitas la doble reserva.
