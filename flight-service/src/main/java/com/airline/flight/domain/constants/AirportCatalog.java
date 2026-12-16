package com.airline.flight.domain.constants;

import com.airline.flight.domain.entities.Airport;
import java.util.List;
import java.util.Optional;

public final class AirportCatalog {

    public static final List<Airport> AIRPORTS = List.of(
            new Airport("LHR", "Heathrow Airport", "London", "United Kingdom", "Europe/London", AirportType.INTERNATIONAL),
            new Airport("JFK", "John F. Kennedy International Airport", "New York", "USA", "America/New_York", AirportType.INTERNATIONAL),
            new Airport("LIM", "Jorge Chávez International Airport", "Lima", "Peru", "America/Lima", AirportType.INTERNATIONAL),
            new Airport("CUZ", "Alejandro Velasco Astete International Airport", "Cusco", "Peru", "America/Lima", AirportType.DOMESTIC));

    private AirportCatalog() {
    }

    public static Optional<Airport> find(String code) {
        return AIRPORTS.stream().filter(airport -> airport.airportCode().equals(code)).findFirst();
    }
}
