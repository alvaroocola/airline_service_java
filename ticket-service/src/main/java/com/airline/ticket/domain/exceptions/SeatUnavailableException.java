package com.airline.ticket.domain.exceptions;

import java.util.Collection;

public class SeatUnavailableException extends RuntimeException {
    public SeatUnavailableException(Collection<String> seats) {
        super("Seats not available: " + String.join(", ", seats));
    }
}
