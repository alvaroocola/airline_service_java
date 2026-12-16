package com.airline.ticket.domain.exceptions;

public class FlightNotFoundException extends RuntimeException {
    public FlightNotFoundException(String flightId) {
        super("Flight " + flightId + " not found");
    }
}
