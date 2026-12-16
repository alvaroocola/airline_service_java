package com.airline.ticket.infrastructure.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PassengerRequest(
        @NotBlank String name,
        @NotBlank String lastName,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$", message = "document must be alphanumeric") String document,
        @NotBlank String typeOfDocument) {
}
