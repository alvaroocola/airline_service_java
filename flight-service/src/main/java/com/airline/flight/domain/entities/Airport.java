package com.airline.flight.domain.entities;

import com.airline.flight.domain.constants.AirportType;

public record Airport(String airportCode, String name, String city, String country, String timeZone,
                      AirportType airportType) {
}
