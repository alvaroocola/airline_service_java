package com.airline.ticket.domain.exceptions;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(String id) {
        super("Ticket not found " + id);
    }
}
