package com.airline.ticket.application.usecases;

import com.airline.ticket.application.dto.ReserveCommand;
import com.airline.ticket.application.dto.TicketDto;
import com.airline.ticket.application.mapper.TicketMapper;
import com.airline.ticket.application.services.InventorySync;
import com.airline.ticket.domain.constants.TicketConstants;
import com.airline.ticket.domain.entities.Fare;
import com.airline.ticket.domain.entities.FlightQuote;
import com.airline.ticket.domain.entities.Ticket;
import com.airline.ticket.domain.exceptions.FlightNotFoundException;
import com.airline.ticket.domain.exceptions.FlightUnavailableException;
import com.airline.ticket.domain.exceptions.InvalidBookingException;
import com.airline.ticket.domain.exceptions.PaymentDeclinedException;
import com.airline.ticket.domain.exceptions.PriceChangedException;
import com.airline.ticket.domain.exceptions.SeatUnavailableException;
import com.airline.ticket.domain.ports.FlightCatalog;
import com.airline.ticket.domain.ports.PaymentGateway;
import com.airline.ticket.domain.ports.TicketRepository;
import com.airline.ticket.domain.services.PricingService;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * No lleva @Transactional a propósito: en medio se llama a otro servicio (el cobro, hasta 8 s) y una
 * transacción abierta durante esa espera retendría la conexión y los bloqueos. Cada paso de base de
 * datos es su propia transacción y, si el cobro falla, se compensa cancelando el ticket.
 */
@Service
public class ReserveTicket {

    private static final BigDecimal TOLERANCE = new BigDecimal("0.005");

    private final TicketRepository tickets;
    private final PaymentGateway payments;
    private final FlightCatalog catalog;
    private final InventorySync inventory;
    private final Clock clock;

    public ReserveTicket(TicketRepository tickets, PaymentGateway payments, FlightCatalog catalog,
                         InventorySync inventory, Clock clock) {
        this.tickets = tickets;
        this.payments = payments;
        this.catalog = catalog;
        this.inventory = inventory;
        this.clock = clock;
    }

    public TicketDto execute(ReserveCommand command) {
        validate(command);
        BigDecimal price = priceFor(command);
        checkSeatsFree(command);

        // El índice único (vuelo, asiento) garantiza que dos reservas simultáneas no ganen las dos.
        Ticket pending = tickets.createPending(Ticket.pending(command.flightId(), command.passengers(),
                command.seats(), price, command.paymentMethod(), command.travelClass(), command.baggageAllowance(),
                clock.instant()));

        charge(pending, command);

        Ticket booked = tickets.confirm(pending.id());
        inventory.trigger();
        return TicketMapper.toDto(booked);
    }

    private void charge(Ticket pending, ReserveCommand command) {
        try {
            PaymentGateway.ChargeResult result = payments.charge(new PaymentGateway.ChargeRequest(pending.id(),
                    pending.price(), TicketConstants.CURRENCY, command.paymentMethod(), command.cardToken()));
            if (!result.approved()) {
                throw new PaymentDeclinedException(result.reason());
            }
        } catch (RuntimeException exception) {
            tickets.cancel(pending.id()); // compensación: se liberan los asientos
            throw exception;
        }
    }

    private void validate(ReserveCommand command) {
        if (command.passengers().isEmpty()) {
            throw new InvalidBookingException("At least one passenger is required");
        }
        if (command.seats().size() != command.passengers().size()) {
            throw new InvalidBookingException("Seats and passengers must be the same amount");
        }
        if (new HashSet<>(command.seats()).size() != command.seats().size()) {
            throw new InvalidBookingException("Duplicated seats in the same booking");
        }
    }

    /** El precio lo decide el servidor con la tarifa vigente; lo que envía el cliente solo se compara. */
    private BigDecimal priceFor(ReserveCommand command) {
        FlightQuote quote = catalog.quote(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException(command.flightId()));
        if (!"Scheduled".equals(quote.status())) {
            throw new FlightUnavailableException("Flight is " + quote.status());
        }
        if (!quote.departureTime().isAfter(clock.instant())) {
            throw new FlightUnavailableException("Flight already departed");
        }
        BigDecimal price = PricingService.price(quote, command.passengers().size(), command.seats().size(),
                command.fare() == null ? Fare.NORMAL : command.fare());
        if (command.expectedPrice() != null
                && command.expectedPrice().subtract(price).abs().compareTo(TOLERANCE) > 0) {
            throw new PriceChangedException(command.expectedPrice(), price);
        }
        return price;
    }

    private void checkSeatsFree(ReserveCommand command) {
        Set<String> occupied = new HashSet<>(tickets.findOccupiedSeats(command.flightId()));
        List<String> taken = command.seats().stream().filter(occupied::contains).toList();
        if (!taken.isEmpty()) {
            throw new SeatUnavailableException(taken);
        }
    }
}
