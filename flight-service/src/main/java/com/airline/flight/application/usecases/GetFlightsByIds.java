package com.airline.flight.application.usecases;

import com.airline.flight.application.dto.FlightDto;
import com.airline.flight.application.mapper.FlightMapper;
import com.airline.flight.domain.ports.FlightRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetFlightsByIds {

    private final FlightRepository flights;

    public GetFlightsByIds(FlightRepository flights) {
        this.flights = flights;
    }

    @Transactional(readOnly = true)
    public List<FlightDto> execute(List<String> ids) {
        return ids == null || ids.isEmpty()
                ? List.of()
                : flights.findAllById(ids).stream().map(FlightMapper::toDto).toList();
    }
}
