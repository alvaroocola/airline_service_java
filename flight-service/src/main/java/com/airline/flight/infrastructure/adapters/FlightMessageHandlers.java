package com.airline.flight.infrastructure.adapters;

import com.airline.common.messaging.MessagePattern;
import com.airline.common.web.ApiResponse;
import com.airline.flight.application.dto.FlightDto;
import com.airline.flight.application.dto.FlightQuoteDto;
import com.airline.flight.application.usecases.ChangeFlightSeats;
import com.airline.flight.application.usecases.GetFlightsByIds;
import com.airline.flight.application.usecases.QuoteFlight;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Entrada por Redis: otro "controlador", pero para mensajes de ticket-service. */
@Component
public class FlightMessageHandlers {

    public record QuoteRequest(String flightId) {
    }

    public record PassengerTicketsRequest(List<String> flights) {
    }

    /** `id` es el vuelo: el nombre viene del contrato original. */
    public record SeatsEvent(String ticketId, String id, int amount) {
    }

    private final QuoteFlight quoteFlight;
    private final GetFlightsByIds getFlightsByIds;
    private final ChangeFlightSeats changeSeats;

    public FlightMessageHandlers(QuoteFlight quoteFlight, GetFlightsByIds getFlightsByIds,
                                 ChangeFlightSeats changeSeats) {
        this.quoteFlight = quoteFlight;
        this.getFlightsByIds = getFlightsByIds;
        this.changeSeats = changeSeats;
    }

    @MessagePattern("FlightQuote")
    public FlightQuoteDto quote(QuoteRequest request) {
        return quoteFlight.execute(request.flightId()).orElse(null);
    }

    @MessagePattern("PassengerTickets")
    public ApiResponse<List<FlightDto>> passengerFlights(PassengerTicketsRequest request) {
        return ApiResponse.success(getFlightsByIds.execute(request.flights()), "Success response", 200);
    }

    @MessagePattern("TicketBooked")
    public Map<String, String> booked(SeatsEvent event) {
        return change(ChangeFlightSeats.Action.RESERVE, event);
    }

    @MessagePattern("TicketCanceled")
    public Map<String, String> canceled(SeatsEvent event) {
        return change(ChangeFlightSeats.Action.RELEASE, event);
    }

    private Map<String, String> change(ChangeFlightSeats.Action action, SeatsEvent event) {
        return Map.of("result", changeSeats.execute(action, event.ticketId(), event.id(), event.amount()).code());
    }
}
