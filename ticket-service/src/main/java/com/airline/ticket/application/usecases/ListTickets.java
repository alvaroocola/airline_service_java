package com.airline.ticket.application.usecases;

import com.airline.ticket.application.dto.TicketDto;
import com.airline.ticket.application.mapper.TicketMapper;
import com.airline.ticket.domain.constants.TicketConstants;
import com.airline.ticket.domain.entities.PageResult;
import com.airline.ticket.domain.ports.TicketRepository;
import org.springframework.stereotype.Service;

@Service
public class ListTickets {

    private final TicketRepository tickets;

    public ListTickets(TicketRepository tickets) {
        this.tickets = tickets;
    }

    /** `page` empieza en 1. Nunca se devuelve toda la tabla. */
    public PageResult<TicketDto> execute(Integer page, Integer limit) {
        int number = page == null ? 1 : page;
        int size = limit == null ? TicketConstants.DEFAULT_PAGE_SIZE : limit;
        return tickets.findPage(number, size).map(TicketMapper::toDto);
    }
}
