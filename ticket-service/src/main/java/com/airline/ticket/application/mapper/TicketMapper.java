package com.airline.ticket.application.mapper;

import com.airline.ticket.application.dto.TicketDto;
import com.airline.ticket.domain.entities.Ticket;

public final class TicketMapper {

    private TicketMapper() {
    }

    public static TicketDto toDto(Ticket t) {
        return toDto(t, t.status().label(), t.paymentState().label(), null);
    }

    public static TicketDto toDto(Ticket t, String status, String paymentStatus, Boolean refundPending) {
        return new TicketDto(t.id(), t.bookingCode(), t.passengers(), t.flightId(), t.price(), t.paymentMethod(),
                paymentStatus, status, t.travelClass(), t.seats(), t.baggageAllowance(), t.createdAt(),
                t.updatedAt(), refundPending);
    }
}
