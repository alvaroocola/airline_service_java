package com.airline.ticket.domain.ports;

import java.math.BigDecimal;

public interface PaymentGateway {

    record ChargeRequest(String ticketId, BigDecimal price, String currency, String paymentMethod, String cardToken) {
    }

    record ChargeResult(boolean approved, String reason) {
    }

    enum RefundResult {
        REFUNDED, NO_PAYMENT
    }

    /** Lanza PaymentUnavailableException si no se sabe si se cobró. */
    ChargeResult charge(ChargeRequest request);

    RefundResult refund(String ticketId);
}
