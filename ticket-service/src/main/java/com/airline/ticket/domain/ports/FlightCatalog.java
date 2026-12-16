package com.airline.ticket.domain.ports;

import com.airline.ticket.domain.entities.FlightQuote;
import java.util.Optional;

public interface FlightCatalog {
    /** Vacío si el vuelo no existe. Lanza CatalogUnavailableException si flight-service no responde. */
    Optional<FlightQuote> quote(String flightId);
}
