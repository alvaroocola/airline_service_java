package com.airline.flight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.airline.flight.application.services.FlightScheduleGenerator;
import com.airline.flight.domain.entities.Flight;
import com.airline.flight.domain.services.FarePolicy;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class FlightDomainTest {

    private static void assertMoney(String expected, BigDecimal actual) {
        // compareTo ignora la escala: 777 y 777.00 son el mismo importe (equals diría que no).
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " got " + actual);
    }

    @Test
    void faresFollowRouteSlotAndClubDiscount() {
        assertMoney("1110", FarePolicy.baseFare("LIM", "CUZ"));
        assertMoney("370", FarePolicy.baseFare("CUZ", "CUZ"));
        assertMoney("1148.85", FarePolicy.fareForSlot(new BigDecimal("1110"), 1));
        assertMoney("777", FarePolicy.clubFare(new BigDecimal("1110")));
    }

    @Test
    void generatesFlightsBetweenDifferentAirportsWithFareAndUniqueNumber() {
        FlightScheduleGenerator generator = new FlightScheduleGenerator(
                Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC));

        List<Flight> flights = generator.generate(List.of("LIM", "CUZ"), 2, 2, 1);

        assertEquals(2 * 30 * 2, flights.size());
        assertTrue(flights.stream().noneMatch(f -> f.departureAirport().equals(f.arrivalAirport())));
        assertTrue(flights.stream().allMatch(f -> f.farePEN().signum() > 0 && f.availableSeats() == f.numberOfSeats()));
        assertEquals(flights.size(),
                flights.stream().map(f -> f.flightNumber() + f.departureTime()).distinct().count());
    }
}
