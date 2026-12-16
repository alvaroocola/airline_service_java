package com.airline.ticket.application.usecases;

import com.airline.ticket.application.dto.TicketDto;
import com.airline.ticket.application.mapper.TicketMapper;
import com.airline.ticket.application.services.InventorySync;
import com.airline.ticket.application.services.Refunds;
import com.airline.ticket.domain.entities.PaymentState;
import com.airline.ticket.domain.entities.Ticket;
import com.airline.ticket.domain.entities.TicketStatus;
import com.airline.ticket.domain.exceptions.TicketNotFoundException;
import com.airline.ticket.domain.ports.TicketRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CancelTicket {

    private final TicketRepository tickets;
    private final InventorySync inventory;
    private final Refunds refunds;

    public CancelTicket(TicketRepository tickets, InventorySync inventory, Refunds refunds) {
        this.tickets = tickets;
        this.inventory = inventory;
        this.refunds = refunds;
    }

    /** Cancelar dos veces no tiene efecto adicional. */
    public TicketDto execute(String ticketId) {
        Ticket ticket = tickets.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));
        if (ticket.status() == TicketStatus.CANCELED) {
            return TicketMapper.toDto(ticket);
        }
        tickets.cancel(ticketId);
        inventory.trigger();

        String canceled = TicketStatus.CANCELED.label();
        if (ticket.paymentState() != PaymentState.COMPLETED) {
            return TicketMapper.toDto(ticket, canceled, ticket.paymentState().label(), null);
        }
        Optional<PaymentState> refunded = refunds.refund(ticketId);
        return TicketMapper.toDto(ticket, canceled, refunded.orElse(ticket.paymentState()).label(),
                refunded.isEmpty());
    }
}
