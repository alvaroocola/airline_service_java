package com.airline.flight.application.usecases;

import com.airline.flight.domain.entities.SeatChangeResult;
import com.airline.flight.domain.ports.FlightRepository;
import com.airline.flight.domain.ports.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChangeFlightSeats {

    public enum Action {
        RESERVE, RELEASE
    }

    private static final Logger log = LoggerFactory.getLogger(ChangeFlightSeats.class);

    private final FlightRepository flights;
    private final ProcessedEventRepository events;

    public ChangeFlightSeats(FlightRepository flights, ProcessedEventRepository events) {
        this.flights = flights;
        this.events = events;
    }

    /** Registrar el aviso y cambiar los asientos van en la misma transacción. Un aviso repetido no hace nada. */
    @Transactional
    public SeatChangeResult execute(Action action, String ticketId, String flightId, int amount) {
        String key = action.name().toLowerCase() + ":" + ticketId;
        if (!events.register(key)) {
            return SeatChangeResult.DUPLICATE;
        }
        int delta = action == Action.RESERVE ? -amount : amount;
        if (!flights.addAvailableSeats(flightId, delta)) {
            log.warn("Seat change {} rejected for flight {} (amount {})", key, flightId, amount);
            return SeatChangeResult.REJECTED;
        }
        return SeatChangeResult.APPLIED;
    }
}
