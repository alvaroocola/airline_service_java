package com.airline.ticket.domain.exceptions;

/** El vuelo existe pero ya no se puede reservar (salió o se canceló). */
public class FlightUnavailableException extends RuntimeException {
    public FlightUnavailableException(String reason) {
        super(reason);
    }
}
