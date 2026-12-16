package com.airline.flight.infrastructure.presentation.request;

import com.airline.flight.application.dto.CreateFlightCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.Instant;

/** El DTO valida la forma de cada campo; las reglas de negocio van en el caso de uso. */
public record CreateFlightRequest(
        @NotBlank String flightNumber,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$") String departureAirport,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$") String arrivalAirport,
        @NotNull Instant departureTime,
        @NotNull Instant arrivalTime,
        @NotBlank String aircraftType,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$") String gate,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$") String terminal,
        @NotBlank @Pattern(regexp = "^[A-Za-z]+$") String status,
        @NotNull Integer availableSeats,
        @NotNull Integer numberOfSeats,
        @NotNull Double duration) {

    public CreateFlightCommand toCommand() {
        return new CreateFlightCommand(flightNumber, departureAirport, arrivalAirport, departureTime, arrivalTime,
                aircraftType, gate, terminal, status, availableSeats, numberOfSeats, duration);
    }
}
