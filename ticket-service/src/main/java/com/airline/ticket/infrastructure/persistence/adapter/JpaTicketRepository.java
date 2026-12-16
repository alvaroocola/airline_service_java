package com.airline.ticket.infrastructure.persistence.adapter;

import com.airline.ticket.domain.entities.InventoryAction;
import com.airline.ticket.domain.entities.InventoryChange;
import com.airline.ticket.domain.entities.PageResult;
import com.airline.ticket.domain.entities.Passenger;
import com.airline.ticket.domain.entities.PaymentState;
import com.airline.ticket.domain.entities.Ticket;
import com.airline.ticket.domain.entities.TicketStatus;
import com.airline.ticket.domain.exceptions.SeatUnavailableException;
import com.airline.ticket.domain.exceptions.TicketNotFoundException;
import com.airline.ticket.domain.ports.TicketRepository;
import com.airline.ticket.infrastructure.persistence.entity.PassengerJpaEntity;
import com.airline.ticket.infrastructure.persistence.entity.SeatJpaEntity;
import com.airline.ticket.infrastructure.persistence.entity.TicketJpaEntity;
import com.airline.ticket.infrastructure.persistence.repository.SpringDataTicketRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/** Las lecturas son transaccionales para poder acceder a las colecciones LAZY al convertir a dominio. */
@Repository
public class JpaTicketRepository implements TicketRepository {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SpringDataTicketRepository jpa;
    private final Clock clock;
    private final TransactionTemplate transaction;

    public JpaTicketRepository(SpringDataTicketRepository jpa, Clock clock, PlatformTransactionManager manager) {
        this.jpa = jpa;
        this.clock = clock;
        this.transaction = new TransactionTemplate(manager);
    }

    /**
     * Con TransactionTemplate (transacción programática) porque, si el código de reserva choca, hay que
     * reintentar en una transacción NUEVA: la que falló queda marcada para rollback.
     */
    @Override
    public Ticket createPending(Ticket ticket) {
        String bookingCode = ticket.bookingCode();
        for (int attempt = 0; attempt < 5; attempt++) {
            TicketJpaEntity entity = toEntity(ticket, bookingCode);
            try {
                return transaction.execute(status -> toDomain(jpa.saveAndFlush(entity)));
            } catch (DataIntegrityViolationException exception) {
                String cause = String.valueOf(exception.getMostSpecificCause().getMessage());
                if (cause.contains("uk_booking_code")) {
                    bookingCode = Ticket.newBookingCode();
                } else if (cause.contains("uk_active_seat")) {
                    throw new SeatUnavailableException(ticket.seats());
                } else {
                    throw exception;
                }
            }
        }
        throw new IllegalStateException("Could not generate a unique booking code");
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Ticket> findById(String id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Ticket> findPage(int page, int size) {
        Page<TicketJpaEntity> result = jpa.findAll(PageRequest.of(page - 1, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))));
        return new PageResult<>(result.getContent().stream().map(this::toDomain).toList(), result.getTotalElements());
    }

    @Override
    @Transactional
    public Ticket confirm(String id) {
        TicketJpaEntity entity = require(id);
        entity.confirm(clock.instant());
        return toDomain(entity); // no hace falta save(): la entidad está gestionada (dirty checking)
    }

    @Override
    @Transactional
    public void cancel(String id) {
        require(id).cancel(clock.instant());
    }

    @Override
    @Transactional
    public int cancelStalePending(Instant olderThan) {
        List<TicketJpaEntity> stale = jpa.findByStatusAndCreatedAtBefore(TicketStatus.PENDING, olderThan);
        stale.forEach(ticket -> ticket.cancel(clock.instant()));
        return stale.size();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findOccupiedSeats(String flightId) {
        return jpa.findActiveSeats(flightId).stream().distinct().toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Ticket> findActiveByDocument(String document) {
        return jpa.findByDocument(document, TicketStatus.CANCELED).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryChange> findPendingInventoryChanges(int limit) {
        Stream<InventoryChange> reserve = jpa
                .findByStatusAndInventoryReservedFalseOrderByUpdatedAtAsc(TicketStatus.BOOKED, Limit.of(limit))
                .stream().map(t -> change(t, InventoryAction.RESERVE));
        Stream<InventoryChange> release = jpa
                .findByStatusAndInventoryReservedTrueAndInventoryReleasedFalseOrderByUpdatedAtAsc(
                        TicketStatus.CANCELED, Limit.of(limit))
                .stream().map(t -> change(t, InventoryAction.RELEASE));
        return Stream.concat(reserve, release).toList();
    }

    @Override
    @Transactional
    public void markInventorySynced(String ticketId, InventoryAction action) {
        TicketJpaEntity ticket = require(ticketId);
        if (action == InventoryAction.RESERVE) {
            ticket.markReserved();
        } else {
            ticket.markReleased();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findPendingRefunds(int limit) {
        return jpa.findByStatusAndPaymentStateOrderByUpdatedAtAsc(TicketStatus.CANCELED, PaymentState.COMPLETED,
                Limit.of(limit)).stream().map(TicketJpaEntity::getId).toList();
    }

    @Override
    @Transactional
    public void setPaymentState(String ticketId, PaymentState state) {
        TicketJpaEntity ticket = require(ticketId);
        if (ticket.getStatus() == TicketStatus.CANCELED) {
            ticket.changePaymentState(state, clock.instant());
        }
    }

    private TicketJpaEntity require(String id) {
        return jpa.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }

    private static InventoryChange change(TicketJpaEntity t, InventoryAction action) {
        return new InventoryChange(t.getId(), t.getFlightId(), t.getPassengers().size(), action);
    }

    private TicketJpaEntity toEntity(Ticket t, String bookingCode) {
        byte[] bytes = new byte[12];
        RANDOM.nextBytes(bytes);
        TicketJpaEntity entity = new TicketJpaEntity(HexFormat.of().formatHex(bytes), bookingCode, t.flightId(),
                t.price(), t.paymentMethod(), t.paymentState(), t.status(), t.travelClass(), t.baggageAllowance(),
                t.createdAt(), t.updatedAt());
        for (int i = 0; i < t.passengers().size(); i++) {
            Passenger p = t.passengers().get(i);
            entity.addPassenger(new PassengerJpaEntity(i, p.name(), p.lastName(), p.document(), p.typeOfDocument()));
        }
        for (int i = 0; i < t.seats().size(); i++) {
            entity.addSeat(new SeatJpaEntity(i, t.flightId(), t.seats().get(i)));
        }
        return entity;
    }

    private Ticket toDomain(TicketJpaEntity e) {
        return new Ticket(e.getId(), e.getBookingCode(), e.getFlightId(),
                e.getPassengers().stream()
                        .map(p -> new Passenger(p.getName(), p.getLastName(), p.getDocument(), p.getTypeOfDocument()))
                        .toList(),
                e.getSeats().stream().map(SeatJpaEntity::getSeat).toList(), e.getPrice(), e.getPaymentMethod(),
                e.getPaymentState(), e.getStatus(), e.getTravelClass(), e.getBaggageAllowance(), e.getCreatedAt(),
                e.getUpdatedAt());
    }
}
