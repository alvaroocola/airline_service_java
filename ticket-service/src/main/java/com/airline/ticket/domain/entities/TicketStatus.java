package com.airline.ticket.domain.entities;

/** Estados cerrados: un enum. El texto que viaja en la API es `label`. */
public enum TicketStatus {
    PENDING("Pending"),
    BOOKED("Booked"),
    CANCELED("Canceled");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
