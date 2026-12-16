package com.airline.ticket.infrastructure.presentation;

import com.airline.ticket.domain.exceptions.CatalogUnavailableException;
import com.airline.ticket.domain.exceptions.FlightNotFoundException;
import com.airline.ticket.domain.exceptions.FlightUnavailableException;
import com.airline.ticket.domain.exceptions.InvalidBookingException;
import com.airline.ticket.domain.exceptions.PaymentDeclinedException;
import com.airline.ticket.domain.exceptions.PaymentUnavailableException;
import com.airline.ticket.domain.exceptions.PriceChangedException;
import com.airline.ticket.domain.exceptions.SeatUnavailableException;

public final class ReservationOutcome {

    private ReservationOutcome() {
    }

    public static String of(Throwable error) {
        if (error instanceof PaymentDeclinedException) return "declined";
        if (error instanceof SeatUnavailableException) return "seat_taken";
        if (error instanceof PriceChangedException) return "price_changed";
        if (error instanceof FlightNotFoundException || error instanceof FlightUnavailableException) {
            return "flight_unavailable";
        }
        if (error instanceof InvalidBookingException) return "invalid";
        if (error instanceof PaymentUnavailableException || error instanceof CatalogUnavailableException) {
            return "service_unavailable";
        }
        return "error";
    }
}
