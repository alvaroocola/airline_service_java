package com.airline.payment.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PaymentDto(String id, String ticketId, BigDecimal price, String currency, String paymentMethod,
                         String paymentStatus, String cardLast4, String cardBrand, String cardName,
                         Instant createdAt, Instant updatedAt) {
}
