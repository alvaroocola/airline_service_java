package com.airline.flight.infrastructure.presentation.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Límites para que el endpoint no pueda generar millones de vuelos en memoria. */
public record GenerateFlightsRequest(
        @NotNull @Min(1) @Max(10) Integer minFlights,
        @NotNull @Min(1) @Max(10) Integer maxFlights,
        @NotNull @Min(1) @Max(12) Integer months) {
}
