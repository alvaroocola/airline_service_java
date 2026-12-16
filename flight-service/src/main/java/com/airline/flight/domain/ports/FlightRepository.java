package com.airline.flight.domain.ports;

import com.airline.flight.domain.entities.Flight;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Puerto: el dominio dice qué necesita; la infraestructura decide cómo. */
public interface FlightRepository {
    Flight save(Flight flight);

    int saveAll(List<Flight> flights);

    Optional<Flight> findById(String id);

    List<Flight> findAllById(Collection<String> ids);

    /** Solo vuelos programados con asientos libres, ordenados por hora de salida. */
    List<Flight> findAvailable(String departureAirport, String arrivalAirport, Instant from, Instant to);

    long count();

    /**
     * Suma `delta` a los asientos libres si el resultado queda entre 0 y la capacidad, en una sola
     * sentencia. Devuelve false si no se pudo aplicar.
     */
    boolean addAvailableSeats(String flightId, int delta);
}
