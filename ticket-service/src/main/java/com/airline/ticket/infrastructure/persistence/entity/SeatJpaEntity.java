package com.airline.ticket.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Un asiento retenido. MySQL no tiene índices únicos parciales, pero permite varios NULL: `active` vale
 * true mientras el asiento está tomado y NULL al liberarlo, así la clave única solo aplica a los activos.
 */
@Entity
@Table(name = "ticket_seats",
        uniqueConstraints = @UniqueConstraint(name = "uk_active_seat", columnNames = {"flight_id", "seat", "active"}))
public class SeatJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id")
    private TicketJpaEntity ticket;

    private int position;
    @Column(name = "flight_id", nullable = false, length = 24)
    private String flightId;
    @Column(nullable = false, length = 4)
    private String seat;
    private Boolean active;

    protected SeatJpaEntity() {
    }

    public SeatJpaEntity(int position, String flightId, String seat) {
        this.position = position;
        this.flightId = flightId;
        this.seat = seat;
        this.active = Boolean.TRUE;
    }

    void assignTo(TicketJpaEntity owner) { ticket = owner; }

    void release() { active = null; }

    public String getSeat() { return seat; }
}
