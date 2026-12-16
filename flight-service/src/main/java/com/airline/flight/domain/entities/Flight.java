package com.airline.flight.domain.entities;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** Entidad de dominio: Java puro, sin Spring ni JPA. Inmutable y con identidad por id. */
public final class Flight {

    private final String id;
    private final String flightNumber;
    private final String departureAirport;
    private final String arrivalAirport;
    private final Instant departureTime;
    private final Instant arrivalTime;
    private final String aircraftType;
    private final String gate;
    private final String terminal;
    private final String status;
    private final double duration;
    private final int numberOfSeats;
    private final int availableSeats;
    private final BigDecimal farePEN;

    public Flight(String id, String flightNumber, String departureAirport, String arrivalAirport,
                  Instant departureTime, Instant arrivalTime, String aircraftType, String gate, String terminal,
                  String status, double duration, int numberOfSeats, int availableSeats, BigDecimal farePEN) {
        this.id = id;
        this.flightNumber = Objects.requireNonNull(flightNumber);
        this.departureAirport = Objects.requireNonNull(departureAirport);
        this.arrivalAirport = Objects.requireNonNull(arrivalAirport);
        this.departureTime = Objects.requireNonNull(departureTime);
        this.arrivalTime = Objects.requireNonNull(arrivalTime);
        this.aircraftType = aircraftType;
        this.gate = gate;
        this.terminal = terminal;
        this.status = status;
        this.duration = duration;
        this.numberOfSeats = numberOfSeats;
        this.availableSeats = availableSeats;
        this.farePEN = farePEN;
    }

    public Flight withFare(BigDecimal fare) {
        return new Flight(id, flightNumber, departureAirport, arrivalAirport, departureTime, arrivalTime,
                aircraftType, gate, terminal, status, duration, numberOfSeats, availableSeats, fare);
    }

    public String id() { return id; }
    public String flightNumber() { return flightNumber; }
    public String departureAirport() { return departureAirport; }
    public String arrivalAirport() { return arrivalAirport; }
    public Instant departureTime() { return departureTime; }
    public Instant arrivalTime() { return arrivalTime; }
    public String aircraftType() { return aircraftType; }
    public String gate() { return gate; }
    public String terminal() { return terminal; }
    public String status() { return status; }
    public double duration() { return duration; }
    public int numberOfSeats() { return numberOfSeats; }
    public int availableSeats() { return availableSeats; }
    public BigDecimal farePEN() { return farePEN; }

    /** Dos vuelos son el mismo si tienen el mismo id. Quien sobrescribe equals sobrescribe hashCode. */
    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Flight flight && id != null && id.equals(flight.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
