package com.airline.payment.domain.entities;

import java.math.BigDecimal;
import java.time.Instant;

public record Payment(String id, String ticketId, BigDecimal price, String currency, String paymentMethod,
                      PaymentStatus paymentStatus, String cardLast4, String cardBrand, String cardName,
                      Instant createdAt, Instant updatedAt, Instant refundedAt) {
}
