package com.airline.ticket.domain.entities;

import java.math.BigDecimal;
import java.time.Instant;

public record FlightQuote(String flightId, String status, Instant departureTime, int availableSeats, String currency,
                          BigDecimal farePEN, BigDecimal clubFarePEN, BigDecimal seatFeePEN) {
}
