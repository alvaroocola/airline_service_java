package com.airline.flight.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record FlightQuoteDto(String flightId, String status, Instant departureTime, int availableSeats,
                             String currency, BigDecimal farePEN, BigDecimal clubFarePEN, BigDecimal seatFeePEN) {
}
