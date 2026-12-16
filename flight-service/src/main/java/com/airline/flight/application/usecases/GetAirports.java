package com.airline.flight.application.usecases;

import com.airline.flight.application.dto.AirportDto;
import com.airline.flight.application.mapper.FlightMapper;
import com.airline.flight.domain.constants.AirportCatalog;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GetAirports {

    public List<AirportDto> execute() {
        return AirportCatalog.AIRPORTS.stream().map(FlightMapper::toDto).toList();
    }
}
