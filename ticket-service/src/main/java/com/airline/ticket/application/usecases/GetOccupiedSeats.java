package com.airline.ticket.application.usecases;

import com.airline.ticket.domain.ports.TicketRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GetOccupiedSeats {

    private final TicketRepository tickets;

    public GetOccupiedSeats(TicketRepository tickets) {
        this.tickets = tickets;
    }

    public List<String> execute(String flightId) {
        return tickets.findOccupiedSeats(flightId);
    }
}
