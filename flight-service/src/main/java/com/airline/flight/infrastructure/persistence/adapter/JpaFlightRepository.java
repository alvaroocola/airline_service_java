package com.airline.flight.infrastructure.persistence.adapter;

import com.airline.flight.domain.constants.FlightConstants;
import com.airline.flight.domain.entities.Flight;
import com.airline.flight.domain.ports.FlightRepository;
import com.airline.flight.infrastructure.persistence.entity.FlightJpaEntity;
import com.airline.flight.infrastructure.persistence.repository.SpringDataFlightRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Collection;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Adaptador: implementa el puerto del dominio con Spring Data y convierte entre los dos modelos. */
@Repository
public class JpaFlightRepository implements FlightRepository {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SpringDataFlightRepository jpa;

    public JpaFlightRepository(SpringDataFlightRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Flight save(Flight flight) {
        return toDomain(jpa.save(toEntity(flight)));
    }

    @Override
    public int saveAll(List<Flight> flights) {
        return jpa.saveAll(flights.stream().map(this::toEntity).toList()).size();
    }

    @Override
    public Optional<Flight> findById(String id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Flight> findAllById(Collection<String> ids) {
        return jpa.findAllById(ids).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Flight> findAvailable(String departure, String arrival, Instant from, Instant to) {
        return jpa.findByDepartureAirportAndArrivalAirportAndStatusAndAvailableSeatsGreaterThanAndDepartureTimeBetweenOrderByDepartureTimeAsc(
                        departure, arrival, FlightConstants.SCHEDULED, 0, from, to)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public long count() {
        return jpa.count();
    }

    @Override
    public boolean addAvailableSeats(String flightId, int delta) {
        return jpa.addAvailableSeats(flightId, delta) == 1;
    }

    /** Ids de 24 caracteres hexadecimales, como los ObjectId del original. */
    private static String newId() {
        byte[] bytes = new byte[12];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private FlightJpaEntity toEntity(Flight f) {
        return new FlightJpaEntity(f.id() == null ? newId() : f.id(), f.flightNumber(), f.departureAirport(),
                f.arrivalAirport(), f.departureTime(), f.arrivalTime(), f.aircraftType(), f.gate(), f.terminal(),
                f.status(), f.duration(), f.numberOfSeats(), f.availableSeats(), f.farePEN());
    }

    private Flight toDomain(FlightJpaEntity e) {
        return new Flight(e.getId(), e.getFlightNumber(), e.getDepartureAirport(), e.getArrivalAirport(),
                e.getDepartureTime(), e.getArrivalTime(), e.getAircraftType(), e.getGate(), e.getTerminal(),
                e.getStatus(), e.getDuration(), e.getNumberOfSeats(), e.getAvailableSeats(), e.getFarePEN());
    }
}
