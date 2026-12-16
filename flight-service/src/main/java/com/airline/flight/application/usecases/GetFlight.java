package com.airline.flight.application.usecases;

import com.airline.flight.application.dto.FlightDto;
import com.airline.flight.application.mapper.FlightMapper;
import com.airline.flight.domain.exceptions.FlightNotFoundException;
import com.airline.flight.domain.ports.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetFlight {

    private final FlightRepository flights;

    public GetFlight(FlightRepository flights) {
        this.flights = flights;
    }

    @Transactional(readOnly = true)
    public FlightDto execute(String id) {
        return flights.findById(id)
                .map(FlightMapper::toDto)
                .orElseThrow(() -> new FlightNotFoundException(id));
    }
}
