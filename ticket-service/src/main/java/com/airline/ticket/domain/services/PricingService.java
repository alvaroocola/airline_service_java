package com.airline.ticket.domain.services;

import com.airline.ticket.domain.entities.Fare;
import com.airline.ticket.domain.entities.FlightQuote;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PricingService {

    private PricingService() {
    }

    /** Total de un tramo: tarifa × pasajeros + cargo por cada asiento elegido. */
    public static BigDecimal price(FlightQuote quote, int passengers, int seats, Fare fare) {
        BigDecimal perPassenger = fare == Fare.CLUB ? quote.clubFarePEN() : quote.farePEN();
        return perPassenger.multiply(BigDecimal.valueOf(passengers))
                .add(quote.seatFeePEN().multiply(BigDecimal.valueOf(seats)))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
