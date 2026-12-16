package com.airline.payment.domain.ports;

import com.airline.payment.domain.entities.Payment;
import com.airline.payment.domain.entities.RefundOutcome;
import java.util.Optional;

public interface PaymentRepository {
    void save(Payment payment);

    Optional<Payment> findById(String id);

    /** Marca como reembolsado el cobro COMPLETED del ticket, de forma atómica e idempotente. */
    RefundOutcome refundByTicket(String ticketId);
}
