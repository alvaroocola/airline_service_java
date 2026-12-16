package com.airline.ticket.application.dto;

import com.airline.ticket.domain.entities.Fare;
import com.airline.ticket.domain.entities.Passenger;
import java.math.BigDecimal;
import java.util.List;

/** `expectedPrice` es el total que vio la persona: solo se compara, el servidor calcula el suyo. */
public record ReserveCommand(String flightId, List<Passenger> passengers, List<String> seats, BigDecimal expectedPrice,
                             Fare fare, String paymentMethod, String cardToken, String travelClass,
                             int baggageAllowance) {
}
