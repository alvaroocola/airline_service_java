package com.airline.ticket.application.dto;

import com.airline.ticket.domain.entities.Passenger;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TicketDto(String id, String bookingCode, List<Passenger> passengers, String flightId, BigDecimal price,
                        String paymentMethod, String paymentStatus, String status,
                        @JsonProperty("class") String travelClass, List<String> seats, int baggageAllowance,
                        Instant createdAt, Instant updatedAt, Boolean refundPending) {
}
