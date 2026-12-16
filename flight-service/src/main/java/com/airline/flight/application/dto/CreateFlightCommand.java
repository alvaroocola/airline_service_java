package com.airline.flight.application.dto;

import java.time.Instant;

public record CreateFlightCommand(String flightNumber, String departureAirport, String arrivalAirport,
                                  Instant departureTime, Instant arrivalTime, String aircraftType, String gate,
                                  String terminal, String status, int availableSeats, int numberOfSeats,
                                  double duration) {
}
