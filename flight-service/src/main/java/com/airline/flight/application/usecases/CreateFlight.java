package com.airline.flight.application.usecases;

import com.airline.flight.application.dto.CreateFlightCommand;
import com.airline.flight.application.dto.FlightDto;
import com.airline.flight.application.mapper.FlightMapper;
import com.airline.flight.domain.entities.Flight;
import com.airline.flight.domain.ports.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Un caso de uso por acción. Depende de la interfaz del repositorio, inyectada por el constructor. */
@Service
public class CreateFlight {

    private final FlightRepository flights;

    public CreateFlight(FlightRepository flights) {
        this.flights = flights;
    }

    @Transactional
    public FlightDto execute(CreateFlightCommand c) {
        // Como el original: un vuelo nuevo tiene libres todos sus asientos.
        Flight flight = new Flight(null, c.flightNumber(), c.departureAirport(), c.arrivalAirport(),
                c.departureTime(), c.arrivalTime(), c.aircraftType(), c.gate(), c.terminal(), c.status(),
                c.duration(), c.numberOfSeats(), c.numberOfSeats(), null);
        return FlightMapper.toDto(flights.save(flight));
    }
}
