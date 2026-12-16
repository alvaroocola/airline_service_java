package com.airline.payment.infrastructure.persistence.repository;

import com.airline.payment.infrastructure.persistence.entity.CardTokenJpaEntity;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataCardTokenRepository extends JpaRepository<CardTokenJpaEntity, String> {

    /** Marcar como usado con la condición en la misma sentencia: dos usos a la vez no pueden ganar los dos. */
    @Modifying(clearAutomatically = true)
    @Query("update CardTokenJpaEntity c set c.used = true where c.token = :token and c.used = false and c.createdAt > :limit")
    int markUsed(@Param("token") String token, @Param("limit") Instant limit);

    @Modifying
    @Query("delete from CardTokenJpaEntity c where c.createdAt <= :limit")
    int deleteOlderThan(@Param("limit") Instant limit);
}
