package com.airline.ticket.infrastructure.persistence.repository;

import com.airline.ticket.infrastructure.persistence.entity.LeaseJpaEntity;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataLeaseRepository extends JpaRepository<LeaseJpaEntity, String> {

    @Modifying
    @Query(value = "insert ignore into leases (name, owner, expires_at) values (:name, :owner, :until)",
            nativeQuery = true)
    int insertIfAbsent(@Param("name") String name, @Param("owner") String owner, @Param("until") Instant until);

    @Modifying
    @Query("""
            update LeaseJpaEntity l set l.owner = :owner, l.expiresAt = :until
            where l.name = :name and (l.owner = :owner or l.expiresAt < :now)
            """)
    int takeOver(@Param("name") String name, @Param("owner") String owner, @Param("until") Instant until,
                 @Param("now") Instant now);
}
