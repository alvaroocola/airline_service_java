package com.airline.ticket.application.dto;

import com.airline.ticket.domain.entities.Passenger;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PassengerBookingsDto(List<Map<String, Object>> flights, Passenger passenger, List<List<String>> seats,
                                   List<BookingDto> bookings) {
}
