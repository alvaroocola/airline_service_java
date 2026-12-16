package com.airline.ticket.domain.entities;

import com.airline.ticket.domain.constants.TicketConstants;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Entidad de dominio. Los asientos van en el mismo orden que los pasajeros.
 * El estado de pago y el de la reserva los decide el servidor, nunca el cliente.
 */
public record Ticket(String id, String bookingCode, String flightId, List<Passenger> passengers, List<String> seats,
                     BigDecimal price, String paymentMethod, PaymentState paymentState, TicketStatus status,
                     String travelClass, int baggageAllowance, Instant createdAt, Instant updatedAt) {

    private static final SecureRandom RANDOM = new SecureRandom();

    public Ticket {
        passengers = List.copyOf(passengers); // copia inmutable: nadie puede modificarla desde fuera
        seats = List.copyOf(seats);
        Objects.requireNonNull(flightId);
    }

    public static Ticket pending(String flightId, List<Passenger> passengers, List<String> seats, BigDecimal price,
                                 String paymentMethod, String travelClass, int baggageAllowance, Instant now) {
        return new Ticket(null, newBookingCode(), flightId, passengers, seats, price, paymentMethod,
                PaymentState.PENDING, TicketStatus.PENDING, travelClass, baggageAllowance, now, now);
    }

    /** Código propio y aleatorio: no se deduce de ningún id. */
    public static String newBookingCode() {
        StringBuilder code = new StringBuilder(TicketConstants.BOOKING_CODE_LENGTH);
        for (int i = 0; i < TicketConstants.BOOKING_CODE_LENGTH; i++) {
            int position = RANDOM.nextInt(TicketConstants.BOOKING_CODE_ALPHABET.length());
            code.append(TicketConstants.BOOKING_CODE_ALPHABET.charAt(position));
        }
        return code.toString();
    }
}
