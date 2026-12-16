package com.airline.payment.infrastructure.persistence.repository;

import com.airline.payment.domain.entities.PaymentStatus;
import com.airline.payment.infrastructure.persistence.entity.PaymentJpaEntity;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataPaymentRepository extends JpaRepository<PaymentJpaEntity, String> {

    @Modifying(clearAutomatically = true)
    @Query("""
            update PaymentJpaEntity p set p.paymentStatus = :to, p.refundedAt = :now, p.updatedAt = :now
            where p.ticketId = :ticketId and p.paymentStatus = :from
            """)
    int changeStatus(@Param("ticketId") String ticketId, @Param("from") PaymentStatus from,
                     @Param("to") PaymentStatus to, @Param("now") Instant now);

    boolean existsByTicketIdAndPaymentStatus(String ticketId, PaymentStatus status);
}
