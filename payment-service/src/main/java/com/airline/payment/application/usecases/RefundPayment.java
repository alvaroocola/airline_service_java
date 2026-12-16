package com.airline.payment.application.usecases;

import com.airline.payment.domain.entities.RefundOutcome;
import com.airline.payment.domain.ports.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefundPayment {

    private final PaymentRepository payments;

    public RefundPayment(PaymentRepository payments) {
        this.payments = payments;
    }

    /** Idempotente: pedirlo otra vez devuelve ALREADY_REFUNDED sin reembolsar de nuevo. */
    @Transactional
    public RefundOutcome execute(String ticketId) {
        return payments.refundByTicket(ticketId);
    }
}
