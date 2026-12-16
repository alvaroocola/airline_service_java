package com.airline.flight.application.services;

import com.airline.flight.domain.constants.FlightConstants;
import com.airline.flight.domain.entities.Aircraft;
import com.airline.flight.domain.entities.Flight;
import com.airline.flight.domain.entities.Route;
import com.airline.flight.domain.services.FarePolicy;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Component;

@Component
public class FlightScheduleGenerator {

    private final Clock clock;

    public FlightScheduleGenerator(Clock clock) {
        this.clock = clock;
    }

    /** Entre `min` y `max` vuelos por día para cada par de aeropuertos distintos, durante `months` × 30 días. */
    public List<Flight> generate(List<String> airports, int min, int max, int months) {
        List<Flight> schedule = new ArrayList<>();
        Instant now = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        // El mismo número de vuelo no puede repetirse en la misma hora de salida (índice único).
        Set<String> usedNumbers = new HashSet<>();

        for (String departure : airports) {
            for (String arrival : airports) {
                if (departure.equals(arrival)) {
                    continue;
                }
                for (int day = 0; day < months * 30; day++) {
                    int perDay = random(min, Math.max(min, max));
                    for (int k = 0; k < perDay; k++) {
                        schedule.add(flight(departure, arrival, now.plus(day, ChronoUnit.DAYS), usedNumbers));
                    }
                }
            }
        }
        return assignFares(schedule);
    }

    private Flight flight(String departure, String arrival, Instant day, Set<String> usedNumbers) {
        Aircraft aircraft = pick(FlightConstants.AIRCRAFTS);
        Instant leaves = day.plus(random(0, 23), ChronoUnit.HOURS);
        int hours = durationHours(new Route(departure, arrival));
        String number = uniqueNumber(usedNumbers, leaves);
        return new Flight(null, number, departure, arrival, leaves, leaves.plus(hours, ChronoUnit.HOURS),
                aircraft.type(), pick(FlightConstants.GATES), pick(FlightConstants.TERMINALS),
                FlightConstants.SCHEDULED, hours, aircraft.seats(), aircraft.seats(), null);
    }

    private int durationHours(Route route) {
        if (FlightConstants.SHORT_ROUTES.contains(route)) {
            return random(1, 3);
        }
        return FlightConstants.MEDIUM_ROUTES.contains(route) ? random(3, 7) : random(7, 15);
    }

    private String uniqueNumber(Set<String> used, Instant departure) {
        String number;
        do {
            number = "FL" + random(1000, 9999);
        } while (!used.add(number + "|" + departure)); // Set.add devuelve false si ya estaba
        return number;
    }

    /** La tarifa sube con cada vuelo anterior del mismo día en la misma ruta. */
    private List<Flight> assignFares(List<Flight> schedule) {
        Map<String, Integer> slots = new HashMap<>();
        return schedule.stream()
                .sorted(Comparator.comparing(Flight::departureTime))
                .map(f -> {
                    String day = f.departureTime().atZone(ZoneOffset.UTC).toLocalDate().toString();
                    String key = f.departureAirport() + "-" + f.arrivalAirport() + "-" + day;
                    int slot = slots.merge(key, 1, Integer::sum) - 1;
                    return f.withFare(FarePolicy.fareForSlot(
                            FarePolicy.baseFare(f.departureAirport(), f.arrivalAirport()), slot));
                })
                .toList();
    }

    private static <T> T pick(List<T> options) {
        return options.get(random(0, options.size() - 1));
    }

    private static int random(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }
}
