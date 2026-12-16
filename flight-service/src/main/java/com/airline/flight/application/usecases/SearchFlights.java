package com.airline.flight.application.usecases;

import com.airline.flight.application.dto.FlightDto;
import com.airline.flight.application.mapper.FlightMapper;
import com.airline.flight.domain.ports.FlightRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchFlights {

    private final FlightRepository flights;

    public SearchFlights(FlightRepository flights) {
        this.flights = flights;
    }

    @Transactional(readOnly = true)
    public List<FlightDto> execute(String departure, String arrival, Instant from, Instant to) {
        return flights.findAvailable(departure, arrival, from, to).stream()
                .map(FlightMapper::toDtoWithFares)
                .toList();
    }
}
