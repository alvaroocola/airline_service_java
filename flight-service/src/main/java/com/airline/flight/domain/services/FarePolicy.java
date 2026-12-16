package com.airline.flight.domain.services;

import com.airline.flight.domain.constants.AirportCatalog;
import com.airline.flight.domain.constants.AirportType;
import com.airline.flight.domain.constants.FlightConstants;
import com.airline.flight.domain.entities.Airport;
import com.airline.flight.domain.entities.Fares;
import com.airline.flight.domain.entities.Flight;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Catálogo de precios: la única fuente. Los importes son BigDecimal, nunca double. */
public final class FarePolicy {

    private FarePolicy() {
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** 100 USD si ambos aeropuertos son nacionales; 300 USD en cualquier otro caso. */
    public static BigDecimal baseFare(String departure, String arrival) {
        boolean domestic = isDomestic(departure) && isDomestic(arrival);
        BigDecimal usd = domestic ? FlightConstants.DOMESTIC_BASE_USD : FlightConstants.INTERNATIONAL_BASE_USD;
        return money(usd.multiply(FlightConstants.USD_TO_PEN));
    }

    private static boolean isDomestic(String code) {
        return AirportCatalog.find(code)
                .map(Airport::airportType)
                .filter(type -> type == AirportType.DOMESTIC)
                .isPresent();
    }

    public static BigDecimal fareForSlot(BigDecimal base, int slot) {
        BigDecimal factor = BigDecimal.ONE.add(FlightConstants.FARE_INCREMENT.multiply(BigDecimal.valueOf(slot)));
        return money(base.multiply(factor));
    }

    public static BigDecimal clubFare(BigDecimal fare) {
        return money(fare.multiply(BigDecimal.ONE.subtract(FlightConstants.CLUB_DISCOUNT)));
    }

    /** La tarifa guardada en el vuelo o, en datos antiguos, la base de su ruta. */
    public static Fares faresOf(Flight flight) {
        BigDecimal fare = flight.farePEN() != null
                ? flight.farePEN()
                : baseFare(flight.departureAirport(), flight.arrivalAirport());
        return new Fares(fare, clubFare(fare), FlightConstants.SEAT_FEE_PEN);
    }
}
