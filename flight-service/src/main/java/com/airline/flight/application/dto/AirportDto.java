package com.airline.flight.application.dto;

public record AirportDto(String airportCode, String name, String city, String country, String timeZone,
                         String airportType) {
}
