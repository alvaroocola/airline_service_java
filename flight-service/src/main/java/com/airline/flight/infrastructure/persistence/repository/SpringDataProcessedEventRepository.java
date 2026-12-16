package com.airline.flight.infrastructure.persistence.repository;

import com.airline.flight.infrastructure.persistence.entity.ProcessedEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataProcessedEventRepository extends JpaRepository<ProcessedEventJpaEntity, String> {

    /** INSERT IGNORE de MySQL: 0 filas si la clave ya existía, sin lanzar excepción. */
    @Modifying
    @Query(value = "insert ignore into processed_events (event_key) values (:key)", nativeQuery = true)
    int insertIfAbsent(@Param("key") String key);
}
