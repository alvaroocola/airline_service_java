package com.airline.ticket.application.services;

import com.airline.ticket.domain.entities.PaymentState;
import com.airline.ticket.domain.ports.PaymentGateway;
import com.airline.ticket.domain.ports.TicketRepository;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Devuelve el dinero de las reservas pagadas que se cancelaron, reintentando hasta confirmarlo. */
@Service
public class Refunds {

    private static final Logger log = LoggerFactory.getLogger(Refunds.class);

    private final TicketRepository tickets;
    private final PaymentGateway payments;
    private final AtomicBoolean running = new AtomicBoolean();

    public Refunds(TicketRepository tickets, PaymentGateway payments) {
        this.tickets = tickets;
        this.payments = payments;
    }

    public int processPending() {
        if (!running.compareAndSet(false, true)) {
            return 0;
        }
        int resolved = 0;
        try {
            for (String ticketId : tickets.findPendingRefunds(50)) {
                if (refund(ticketId).isEmpty()) {
                    break;
                }
                resolved++;
            }
        } finally {
            running.set(false);
        }
        return resolved;
    }

    /** Vacío si payment-service no respondió: el reembolso queda pendiente. */
    public Optional<PaymentState> refund(String ticketId) {
        try {
            PaymentState state = payments.refund(ticketId) == PaymentGateway.RefundResult.REFUNDED
                    ? PaymentState.REFUNDED
                    : PaymentState.UNREFUNDABLE;
            tickets.setPaymentState(ticketId, state);
            return Optional.of(state);
        } catch (RuntimeException exception) {
            log.warn("Refund for ticket {} not completed: {}", ticketId, exception.getMessage());
            return Optional.empty();
        }
    }
}
