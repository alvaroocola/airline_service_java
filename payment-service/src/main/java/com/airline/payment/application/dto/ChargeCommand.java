package com.airline.payment.application.dto;

import java.math.BigDecimal;

public record ChargeCommand(String ticketId, BigDecimal price, String currency, String paymentMethod,
                            String cardToken) {
}
