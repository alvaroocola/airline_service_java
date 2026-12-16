package com.airline.flight.application.mapper;

import com.airline.flight.application.dto.AirportDto;
import com.airline.flight.application.dto.FlightDto;
import com.airline.flight.domain.entities.Airport;
import com.airline.flight.domain.entities.Fares;
import com.airline.flight.domain.entities.Flight;
import com.airline.flight.domain.services.FarePolicy;

public final class FlightMapper {

    private FlightMapper() {
    }

    public static FlightDto toDto(Flight flight) {
        return toDto(flight, flight.farePEN(), null, null);
    }

    public static FlightDto toDtoWithFares(Flight flight) {
        Fares fares = FarePolicy.faresOf(flight);
        return toDto(flight, fares.farePEN(), fares.clubFarePEN(), fares.seatFeePEN());
    }

    private static FlightDto toDto(Flight f, java.math.BigDecimal fare, java.math.BigDecimal club,
                                   java.math.BigDecimal seatFee) {
        return new FlightDto(f.id(), f.flightNumber(), f.departureAirport(), f.arrivalAirport(), f.departureTime(),
                f.arrivalTime(), f.aircraftType(), f.gate(), f.terminal(), f.status(), f.duration(),
                f.availableSeats(), f.numberOfSeats(), fare, club, seatFee);
    }

    public static AirportDto toDto(Airport a) {
        return new AirportDto(a.airportCode(), a.name(), a.city(), a.country(), a.timeZone(),
                a.airportType().label());
    }
}
