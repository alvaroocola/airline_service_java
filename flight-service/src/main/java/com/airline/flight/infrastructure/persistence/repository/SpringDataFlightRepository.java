package com.airline.flight.infrastructure.persistence.repository;

import com.airline.flight.infrastructure.persistence.entity.FlightJpaEntity;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Spring Data genera la implementación. */
public interface SpringDataFlightRepository extends JpaRepository<FlightJpaEntity, String> {

    /** Consulta derivada del nombre del método. */
    List<FlightJpaEntity>
    findByDepartureAirportAndArrivalAirportAndStatusAndAvailableSeatsGreaterThanAndDepartureTimeBetweenOrderByDepartureTimeAsc(
            String departureAirport, String arrivalAirport, String status, int minSeats, Instant from, Instant to);

    /** JPQL: condición y actualización en una sola sentencia, sin leer antes (sin condición de carrera). */
    @Modifying(clearAutomatically = true)
    @Query("""
            update FlightJpaEntity f set f.availableSeats = f.availableSeats + :delta
            where f.id = :id and f.availableSeats + :delta between 0 and f.numberOfSeats
            """)
    int addAvailableSeats(@Param("id") String id, @Param("delta") int delta);
}
