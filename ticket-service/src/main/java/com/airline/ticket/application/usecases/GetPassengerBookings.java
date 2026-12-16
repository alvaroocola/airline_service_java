package com.airline.ticket.application.usecases;

import com.airline.ticket.application.dto.BookingDto;
import com.airline.ticket.application.dto.PassengerBookingsDto;
import com.airline.ticket.domain.entities.Passenger;
import com.airline.ticket.domain.entities.Ticket;
import com.airline.ticket.domain.ports.FlightDirectory;
import com.airline.ticket.domain.ports.TicketRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class GetPassengerBookings {

    private final TicketRepository tickets;
    private final FlightDirectory flights;

    public GetPassengerBookings(TicketRepository tickets, FlightDirectory flights) {
        this.tickets = tickets;
        this.flights = flights;
    }

    public PassengerBookingsDto execute(String document) {
        List<Ticket> found = tickets.findActiveByDocument(document);
        if (found.isEmpty()) {
            return new PassengerBookingsDto(List.of(), null, null, List.of());
        }
        List<Map<String, Object>> details = flights.findByIds(found.stream().map(Ticket::flightId).distinct().toList());
        // List → Map por id para no recorrer la lista una vez por reserva.
        Map<String, Map<String, Object>> byId = details.stream()
                .collect(Collectors.toMap(f -> String.valueOf(f.get("id")), Function.identity(), (a, b) -> a));

        Passenger passenger = found.get(0).passengers().stream()
                .filter(p -> p.document().equals(document))
                .findFirst()
                .orElse(null);
        List<BookingDto> bookings = found.stream()
                .map(t -> new BookingDto(t.id(), t.bookingCode(), t.flightId(), t.status().label(),
                        seatOf(t, document), t.createdAt(), byId.get(t.flightId())))
                .toList();
        return new PassengerBookingsDto(details, passenger, found.stream().map(Ticket::seats).toList(), bookings);
    }

    /** Los asientos van en el mismo orden que los pasajeros. */
    private static String seatOf(Ticket ticket, String document) {
        for (int i = 0; i < ticket.passengers().size() && i < ticket.seats().size(); i++) {
            if (ticket.passengers().get(i).document().equals(document)) {
                return ticket.seats().get(i);
            }
        }
        return null;
    }
}
