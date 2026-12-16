package com.airline.payment.infrastructure.persistence.adapter;

import com.airline.payment.domain.entities.Payment;
import com.airline.payment.domain.entities.PaymentStatus;
import com.airline.payment.domain.entities.RefundOutcome;
import com.airline.payment.domain.ports.PaymentRepository;
import com.airline.payment.infrastructure.persistence.entity.PaymentJpaEntity;
import com.airline.payment.infrastructure.persistence.repository.SpringDataPaymentRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaPaymentRepository implements PaymentRepository {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SpringDataPaymentRepository jpa;
    private final Clock clock;

    public JpaPaymentRepository(SpringDataPaymentRepository jpa, Clock clock) {
        this.jpa = jpa;
        this.clock = clock;
    }

    @Override
    public void save(Payment p) {
        byte[] bytes = new byte[12];
        RANDOM.nextBytes(bytes);
        String id = p.id() == null ? HexFormat.of().formatHex(bytes) : p.id();
        jpa.save(new PaymentJpaEntity(id, p.ticketId(), p.price(), p.currency(), p.paymentMethod(),
                p.paymentStatus(), p.cardLast4(), p.cardBrand(), p.cardName(), p.createdAt(), p.updatedAt(),
                p.refundedAt()));
    }

    @Override
    public Optional<Payment> findById(String id) {
        return jpa.findById(id).map(e -> new Payment(e.getId(), e.getTicketId(), e.getPrice(), e.getCurrency(),
                e.getPaymentMethod(), e.getPaymentStatus(), e.getCardLast4(), e.getCardBrand(), e.getCardName(),
                e.getCreatedAt(), e.getUpdatedAt(), e.getRefundedAt()));
    }

    @Override
    public RefundOutcome refundByTicket(String ticketId) {
        if (jpa.changeStatus(ticketId, PaymentStatus.COMPLETED, PaymentStatus.REFUNDED, clock.instant()) > 0) {
            return RefundOutcome.REFUNDED;
        }
        return jpa.existsByTicketIdAndPaymentStatus(ticketId, PaymentStatus.REFUNDED)
                ? RefundOutcome.ALREADY_REFUNDED
                : RefundOutcome.NOT_FOUND;
    }
}
