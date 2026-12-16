package com.airline.ticket.application.usecases;

import com.airline.ticket.domain.ports.TicketRepository;
import java.time.Clock;
import java.time.Duration;
import org.springframework.stereotype.Service;

@Service
public class ExpireStaleTickets {

    private final TicketRepository tickets;
    private final Clock clock;

    public ExpireStaleTickets(TicketRepository tickets, Clock clock) {
        this.tickets = tickets;
        this.clock = clock;
    }

    /** Libera los asientos de reservas que quedaron Pending (el servicio cayó entre crear y cobrar). */
    public int execute(Duration ttl) {
        return tickets.cancelStalePending(clock.instant().minus(ttl));
    }
}
