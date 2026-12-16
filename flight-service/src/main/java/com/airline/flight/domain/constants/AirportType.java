package com.airline.flight.domain.constants;

public enum AirportType {
    DOMESTIC("Domestic"),
    INTERNATIONAL("International");

    private final String label;

    AirportType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
