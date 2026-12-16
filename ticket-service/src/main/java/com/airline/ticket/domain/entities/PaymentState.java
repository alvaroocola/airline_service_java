package com.airline.ticket.domain.entities;

public enum PaymentState {
    PENDING("Pending"),
    COMPLETED("Completed"),
    REFUNDED("Refunded"),
    UNREFUNDABLE("Unrefundable");

    private final String label;

    PaymentState(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
