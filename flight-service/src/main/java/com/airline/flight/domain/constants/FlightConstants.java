package com.airline.flight.domain.constants;

import com.airline.flight.domain.entities.Aircraft;
import com.airline.flight.domain.entities.Route;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** Un texto o número por defecto va en una constante `static final`; un conjunto cerrado, en un enum. */
public final class FlightConstants {

    public static final String SCHEDULED = "Scheduled";

    public static final BigDecimal USD_TO_PEN = new BigDecimal("3.7");
    public static final BigDecimal DOMESTIC_BASE_USD = new BigDecimal("100");
    public static final BigDecimal INTERNATIONAL_BASE_USD = new BigDecimal("300");
    /** Cada vuelo del día sube 3,5 % respecto al anterior. */
    public static final BigDecimal FARE_INCREMENT = new BigDecimal("0.035");
    public static final BigDecimal CLUB_DISCOUNT = new BigDecimal("0.30");
    /** Por persona y tramo. */
    public static final BigDecimal SEAT_FEE_PEN = new BigDecimal("37");

    public static final List<Aircraft> AIRCRAFTS = List.of(
            new Aircraft("Airbus A320", 180),
            new Aircraft("Boeing 737", 160),
            new Aircraft("Embraer E190", 100),
            new Aircraft("Airbus A330", 300),
            new Aircraft("Boeing 777", 350));

    public static final List<String> GATES = List.of("A1", "B2", "C3", "D4");
    public static final List<String> TERMINALS = List.of("T1", "T2", "T3");

    /** Set: solo importa si la ruta está; `record` ya trae equals y hashCode. */
    public static final Set<Route> SHORT_ROUTES = Set.of(
            new Route("LIM", "CUZ"), new Route("JFK", "LHR"), new Route("CUZ", "LIM"));
    public static final Set<Route> MEDIUM_ROUTES = Set.of(
            new Route("LIM", "JFK"), new Route("LHR", "JFK"), new Route("CUZ", "LHR"));

    private FlightConstants() {
    }
}
