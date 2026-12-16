package com.airline.flight.application.usecases;

import com.airline.flight.application.dto.FlightQuoteDto;
import com.airline.flight.domain.entities.Fares;
import com.airline.flight.domain.ports.FlightRepository;
import com.airline.flight.domain.services.FarePolicy;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuoteFlight {

    private final FlightRepository flights;

    public QuoteFlight(FlightRepository flights) {
        this.flights = flights;
    }

    /** Vacío si el vuelo no existe: aquí la ausencia es una respuesta válida, no un error. */
    @Transactional(readOnly = true)
    public Optional<FlightQuoteDto> execute(String flightId) {
        return flights.findById(flightId).map(flight -> {
            Fares fares = FarePolicy.faresOf(flight);
            return new FlightQuoteDto(flight.id(), flight.status(), flight.departureTime(), flight.availableSeats(),
                    "PEN", fares.farePEN(), fares.clubFarePEN(), fares.seatFeePEN());
        });
    }
}
