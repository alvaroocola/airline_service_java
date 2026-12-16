package com.airline.flight.domain.entities;

public enum SeatChangeResult {
    APPLIED,
    DUPLICATE,
    REJECTED;

    public String code() {
        return name().toLowerCase();
    }
}
