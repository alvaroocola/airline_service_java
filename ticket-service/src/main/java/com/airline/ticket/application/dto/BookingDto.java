package com.airline.ticket.application.dto;

import java.time.Instant;
import java.util.Map;

public record BookingDto(String ticketId, String bookingCode, String flightId, String status, String seat,
                         Instant createdAt, Map<String, Object> flight) {
}
