package com.airline.ticket.domain.ports;

import java.util.List;
import java.util.Map;

public interface FlightDirectory {
    /** Datos de varios vuelos tal como los da flight-service. */
    List<Map<String, Object>> findByIds(List<String> flightIds);
}
