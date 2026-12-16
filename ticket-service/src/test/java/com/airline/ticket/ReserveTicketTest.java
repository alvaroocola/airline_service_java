package com.airline.ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airline.ticket.application.dto.ReserveCommand;
import com.airline.ticket.application.dto.TicketDto;
import com.airline.ticket.application.services.InventorySync;
import com.airline.ticket.application.usecases.ReserveTicket;
import com.airline.ticket.domain.entities.Fare;
import com.airline.ticket.domain.entities.FlightQuote;
import com.airline.ticket.domain.entities.Passenger;
import com.airline.ticket.domain.entities.PaymentState;
import com.airline.ticket.domain.entities.Ticket;
import com.airline.ticket.domain.entities.TicketStatus;
import com.airline.ticket.domain.exceptions.FlightNotFoundException;
import com.airline.ticket.domain.exceptions.PaymentDeclinedException;
import com.airline.ticket.domain.exceptions.PriceChangedException;
import com.airline.ticket.domain.exceptions.SeatUnavailableException;
import com.airline.ticket.domain.ports.FlightCatalog;
import com.airline.ticket.domain.ports.PaymentGateway;
import com.airline.ticket.domain.ports.TicketRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReserveTicketTest {

    private static final Instant NOW = Instant.parse("2030-01-01T00:00:00Z");

    @Mock
    private TicketRepository tickets;
    @Mock
    private PaymentGateway payments;
    @Mock
    private FlightCatalog catalog;
    @Mock
    private InventorySync inventory;

    private ReserveTicket reserve;

    @BeforeEach
    void setUp() {
        reserve = new ReserveTicket(tickets, payments, catalog, inventory, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private ReserveCommand command(String expectedPrice) {
        return new ReserveCommand("F1",
                List.of(new Passenger("Ana", "Diaz", "1", "DNI"), new Passenger("Luis", "Paz", "2", "DNI")),
                List.of("A1", "A2"), expectedPrice == null ? null : new BigDecimal(expectedPrice), Fare.NORMAL,
                "credit", "a".repeat(48), "Economy", 50);
    }

    private void flightExists() {
        when(catalog.quote("F1")).thenReturn(Optional.of(new FlightQuote("F1", "Scheduled", NOW.plusSeconds(3600),
                10, "PEN", new BigDecimal("150"), new BigDecimal("105"), new BigDecimal("37"))));
    }

    private void saveReturnsWithId() {
        when(tickets.createPending(any())).thenAnswer(call -> {
            Ticket t = call.getArgument(0);
            return new Ticket("T1", t.bookingCode(), t.flightId(), t.passengers(), t.seats(), t.price(),
                    t.paymentMethod(), t.paymentState(), t.status(), t.travelClass(), t.baggageAllowance(),
                    t.createdAt(), t.updatedAt());
        });
    }

    @Test
    void computesThePriceOnTheServerAndBooks() {
        flightExists();
        saveReturnsWithId();
        when(payments.charge(any())).thenReturn(new PaymentGateway.ChargeResult(true, null));
        when(tickets.confirm("T1")).thenReturn(new Ticket("T1", "ABCDEFGH", "F1", List.of(), List.of("A1"),
                new BigDecimal("374.00"), "credit", PaymentState.COMPLETED, TicketStatus.BOOKED, "Economy", 50,
                NOW, NOW));

        TicketDto ticket = reserve.execute(command("374"));

        ArgumentCaptor<Ticket> pending = ArgumentCaptor.forClass(Ticket.class);
        verify(tickets).createPending(pending.capture());
        assertEquals(new BigDecimal("374.00"), pending.getValue().price()); // 2 × 150 + 2 × 37
        assertEquals("Booked", ticket.status());
        verify(inventory).trigger();
    }

    @Test
    void rejectsAManipulatedPriceWithoutCharging() {
        flightExists();

        assertThrows(PriceChangedException.class, () -> reserve.execute(command("1")));
        verify(payments, never()).charge(any());
    }

    @Test
    void unknownFlight() {
        when(catalog.quote("F1")).thenReturn(Optional.empty());

        assertThrows(FlightNotFoundException.class, () -> reserve.execute(command(null)));
    }

    @Test
    void occupiedSeatIsNotCharged() {
        flightExists();
        when(tickets.findOccupiedSeats("F1")).thenReturn(List.of("A2"));

        assertThrows(SeatUnavailableException.class, () -> reserve.execute(command(null)));
        verify(payments, never()).charge(any());
    }

    @Test
    void declinedPaymentCancelsTheTicket() {
        flightExists();
        saveReturnsWithId();
        when(payments.charge(any())).thenReturn(new PaymentGateway.ChargeResult(false, "Invalid Card"));

        assertThrows(PaymentDeclinedException.class, () -> reserve.execute(command(null)));
        verify(tickets).cancel("T1");
        verify(inventory, never()).trigger();
    }
}
