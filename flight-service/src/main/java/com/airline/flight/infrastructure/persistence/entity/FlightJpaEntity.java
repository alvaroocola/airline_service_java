package com.airline.flight.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/** La forma en la base de datos. No sale de la infraestructura: el adaptador la convierte a dominio. */
@Entity
@Table(name = "flights",
        uniqueConstraints = @UniqueConstraint(name = "uk_flight_number_departure",
                columnNames = {"flight_number", "departure_time"}),
        indexes = @Index(name = "ix_flight_route", columnList = "departure_airport, arrival_airport, departure_time"))
@EntityListeners(AuditingEntityListener.class)
public class FlightJpaEntity {

    @Id
    @Column(length = 24)
    private String id;
    @Column(name = "flight_number", nullable = false)
    private String flightNumber;
    @Column(name = "departure_airport", nullable = false, length = 3)
    private String departureAirport;
    @Column(name = "arrival_airport", nullable = false, length = 3)
    private String arrivalAirport;
    @Column(name = "departure_time", nullable = false)
    private Instant departureTime;
    @Column(nullable = false)
    private Instant arrivalTime;
    private String aircraftType;
    private String gate;
    private String terminal;
    @Column(nullable = false)
    private String status;
    private double duration;
    private int numberOfSeats;
    private int availableSeats;
    @Column(name = "fare_pen", precision = 12, scale = 2)
    private BigDecimal farePEN;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;

    /** JPA exige un constructor sin argumentos. */
    protected FlightJpaEntity() {
    }

    public FlightJpaEntity(String id, String flightNumber, String departureAirport, String arrivalAirport,
                           Instant departureTime, Instant arrivalTime, String aircraftType, String gate,
                           String terminal, String status, double duration, int numberOfSeats, int availableSeats,
                           BigDecimal farePEN) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.aircraftType = aircraftType;
        this.gate = gate;
        this.terminal = terminal;
        this.status = status;
        this.duration = duration;
        this.numberOfSeats = numberOfSeats;
        this.availableSeats = availableSeats;
        this.farePEN = farePEN;
    }

    public String getId() { return id; }
    public String getFlightNumber() { return flightNumber; }
    public String getDepartureAirport() { return departureAirport; }
    public String getArrivalAirport() { return arrivalAirport; }
    public Instant getDepartureTime() { return departureTime; }
    public Instant getArrivalTime() { return arrivalTime; }
    public String getAircraftType() { return aircraftType; }
    public String getGate() { return gate; }
    public String getTerminal() { return terminal; }
    public String getStatus() { return status; }
    public double getDuration() { return duration; }
    public int getNumberOfSeats() { return numberOfSeats; }
    public int getAvailableSeats() { return availableSeats; }
    public BigDecimal getFarePEN() { return farePEN; }
}
