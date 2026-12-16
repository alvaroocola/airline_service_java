package com.airline.ticket.application.usecases;

import com.airline.ticket.application.dto.TicketDto;
import com.airline.ticket.application.mapper.TicketMapper;
import com.airline.ticket.domain.exceptions.TicketNotFoundException;
import com.airline.ticket.domain.ports.TicketRepository;
import org.springframework.stereotype.Service;

@Service
public class GetTicket {

    private final TicketRepository tickets;

    public GetTicket(TicketRepository tickets) {
        this.tickets = tickets;
    }

    public TicketDto execute(String id) {
        return tickets.findById(id)
                .map(TicketMapper::toDto)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }
}
