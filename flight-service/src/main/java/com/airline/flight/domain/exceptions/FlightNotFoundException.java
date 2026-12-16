package com.airline.flight.domain.exceptions;

/** Unchecked (hereda de RuntimeException): no obliga a declararla y provoca rollback. */
public class FlightNotFoundException extends RuntimeException {
    public FlightNotFoundException(String id) {
        super("Flight not found " + id);
    }
}
