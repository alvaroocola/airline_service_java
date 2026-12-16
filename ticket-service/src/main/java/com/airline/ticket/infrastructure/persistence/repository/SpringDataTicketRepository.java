package com.airline.ticket.infrastructure.persistence.repository;

import com.airline.ticket.domain.entities.PaymentState;
import com.airline.ticket.domain.entities.TicketStatus;
import com.airline.ticket.infrastructure.persistence.entity.TicketJpaEntity;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataTicketRepository extends JpaRepository<TicketJpaEntity, String> {

    @Query("select s.seat from SeatJpaEntity s where s.ticket.flightId = :flightId and s.active = true")
    List<String> findActiveSeats(@Param("flightId") String flightId);

    @Query("""
            select t from TicketJpaEntity t
            where t.status <> :canceled
              and exists (select 1 from PassengerJpaEntity p where p.ticket = t and p.document = :document)
            order by t.createdAt
            """)
    List<TicketJpaEntity> findByDocument(@Param("document") String document, @Param("canceled") TicketStatus canceled);

    List<TicketJpaEntity> findByStatusAndCreatedAtBefore(TicketStatus status, Instant limit);

    List<TicketJpaEntity> findByStatusAndInventoryReservedFalseOrderByUpdatedAtAsc(TicketStatus status, Limit limit);

    List<TicketJpaEntity> findByStatusAndInventoryReservedTrueAndInventoryReleasedFalseOrderByUpdatedAtAsc(
            TicketStatus status, Limit limit);

    List<TicketJpaEntity> findByStatusAndPaymentStateOrderByUpdatedAtAsc(TicketStatus status, PaymentState state,
                                                                         Limit limit);
}
