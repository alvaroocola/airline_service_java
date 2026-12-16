package com.airline.flight.application.usecases;

import com.airline.flight.application.services.FlightScheduleGenerator;
import com.airline.flight.domain.constants.AirportCatalog;
import com.airline.flight.domain.entities.Airport;
import com.airline.flight.domain.entities.Flight;
import com.airline.flight.domain.ports.FlightRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GenerateFlights {

    public record Result(long numberOfFlights, boolean alreadyGenerated) {
    }

    private final FlightRepository flights;
    private final FlightScheduleGenerator generator;

    public GenerateFlights(FlightRepository flights, FlightScheduleGenerator generator) {
        this.flights = flights;
        this.generator = generator;
    }

    /** Solo genera si no hay vuelos. Todo o nada: si falla un insert, no queda ninguno. */
    @Transactional
    public Result execute(int minPerDay, int maxPerDay, int months) {
        long existing = flights.count();
        if (existing > 0) {
            return new Result(existing, true);
        }
        List<String> airports = AirportCatalog.AIRPORTS.stream().map(Airport::airportCode).toList();
        List<Flight> schedule = generator.generate(airports, minPerDay, maxPerDay, months);
        flights.saveAll(schedule);
        return new Result(schedule.size(), false);
    }
}
