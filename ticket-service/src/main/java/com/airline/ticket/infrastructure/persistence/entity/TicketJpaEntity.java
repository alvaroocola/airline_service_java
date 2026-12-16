package com.airline.ticket.infrastructure.persistence.entity;

import com.airline.ticket.domain.entities.PaymentState;
import com.airline.ticket.domain.entities.TicketStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.DynamicUpdate;

/*
 * @DynamicUpdate: el UPDATE incluye solo las columnas que cambiaron. Sin él, dos transacciones que tocan campos
 * distintos del mismo ticket (el relevo marca inventoryReleased mientras el reembolso cambia paymentState)
 * se pisan: la segunda reescribe todas las columnas con los valores que leyó antes.
 */
@Entity
@DynamicUpdate
@Table(name = "tickets",
        uniqueConstraints = @UniqueConstraint(name = "uk_booking_code", columnNames = "booking_code"),
        indexes = @Index(name = "ix_ticket_sync", columnList = "status, inventory_reserved, inventory_released"))
public class TicketJpaEntity {

    @Id
    @Column(length = 24)
    private String id;
    @Column(name = "booking_code", length = 8)
    private String bookingCode;
    @Column(name = "flight_id", nullable = false, length = 24)
    private String flightId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    private String paymentMethod;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentState paymentState;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;
    private String travelClass;
    private int baggageAllowance;
    private Instant createdAt;
    private Instant updatedAt;
    @Column(name = "inventory_reserved", nullable = false)
    private boolean inventoryReserved;
    @Column(name = "inventory_released", nullable = false)
    private boolean inventoryReleased;

    // Relaciones LAZY (por defecto en @OneToMany). cascade = ALL guarda y borra los hijos con el ticket;
    // @BatchSize los carga en bloques y evita el problema N+1 al listar.
    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @BatchSize(size = 100)
    private List<PassengerJpaEntity> passengers = new ArrayList<>();

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @BatchSize(size = 100)
    private List<SeatJpaEntity> seats = new ArrayList<>();

    protected TicketJpaEntity() {
    }

    public TicketJpaEntity(String id, String bookingCode, String flightId, BigDecimal price, String paymentMethod,
                           PaymentState paymentState, TicketStatus status, String travelClass, int baggageAllowance,
                           Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.bookingCode = bookingCode;
        this.flightId = flightId;
        this.price = price;
        this.paymentMethod = paymentMethod;
        this.paymentState = paymentState;
        this.status = status;
        this.travelClass = travelClass;
        this.baggageAllowance = baggageAllowance;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Sincroniza los dos lados de la relación. */
    public void addPassenger(PassengerJpaEntity passenger) {
        passengers.add(passenger);
        passenger.assignTo(this);
    }

    public void addSeat(SeatJpaEntity seat) {
        seats.add(seat);
        seat.assignTo(this);
    }

    public void confirm(Instant now) {
        status = TicketStatus.BOOKED;
        paymentState = PaymentState.COMPLETED;
        updatedAt = now;
    }

    public void cancel(Instant now) {
        status = TicketStatus.CANCELED;
        updatedAt = now;
        seats.forEach(SeatJpaEntity::release);
    }

    public void changePaymentState(PaymentState state, Instant now) {
        paymentState = state;
        updatedAt = now;
    }

    public void markReserved() { inventoryReserved = true; }
    public void markReleased() { inventoryReleased = true; }

    public String getId() { return id; }
    public String getBookingCode() { return bookingCode; }
    public String getFlightId() { return flightId; }
    public BigDecimal getPrice() { return price; }
    public String getPaymentMethod() { return paymentMethod; }
    public PaymentState getPaymentState() { return paymentState; }
    public TicketStatus getStatus() { return status; }
    public String getTravelClass() { return travelClass; }
    public int getBaggageAllowance() { return baggageAllowance; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<PassengerJpaEntity> getPassengers() { return passengers; }
    public List<SeatJpaEntity> getSeats() { return seats; }
}
