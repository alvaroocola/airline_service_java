package com.airline.flight.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.Instant;

/** clubFarePEN y seatFeePEN solo van en la búsqueda de disponibles. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FlightDto(String id, String flightNumber, String departureAirport, String arrivalAirport,
                        Instant departureTime, Instant arrivalTime, String aircraftType, String gate,
                        String terminal, String status, double duration, int availableSeats, int numberOfSeats,
                        BigDecimal farePEN, BigDecimal clubFarePEN, BigDecimal seatFeePEN) {
}
