package com.airline.ticket.infrastructure.presentation.controller;

import com.airline.common.web.ApiResponse;
import com.airline.ticket.application.dto.PassengerBookingsDto;
import com.airline.ticket.application.dto.TicketDto;
import com.airline.ticket.application.usecases.CancelTicket;
import com.airline.ticket.application.usecases.GetOccupiedSeats;
import com.airline.ticket.application.usecases.GetPassengerBookings;
import com.airline.ticket.application.usecases.GetTicket;
import com.airline.ticket.application.usecases.ListTickets;
import com.airline.ticket.application.usecases.ReserveTicket;
import com.airline.ticket.domain.entities.PageResult;
import com.airline.ticket.domain.exceptions.CatalogUnavailableException;
import com.airline.ticket.infrastructure.adapters.BookingMetrics;
import com.airline.ticket.infrastructure.presentation.ReservationOutcome;
import com.airline.ticket.infrastructure.presentation.request.ReserveRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private static final String ID = "^[a-fA-F0-9]{24}$";

    private final ReserveTicket reserveTicket;
    private final CancelTicket cancelTicket;
    private final GetTicket getTicket;
    private final ListTickets listTickets;
    private final GetOccupiedSeats getOccupiedSeats;
    private final GetPassengerBookings getPassengerBookings;
    private final BookingMetrics metrics;

    public TicketController(ReserveTicket reserveTicket, CancelTicket cancelTicket, GetTicket getTicket,
                            ListTickets listTickets, GetOccupiedSeats getOccupiedSeats,
                            GetPassengerBookings getPassengerBookings, BookingMetrics metrics) {
        this.reserveTicket = reserveTicket;
        this.cancelTicket = cancelTicket;
        this.getTicket = getTicket;
        this.listTickets = listTickets;
        this.getOccupiedSeats = getOccupiedSeats;
        this.getPassengerBookings = getPassengerBookings;
        this.metrics = metrics;
    }

    @PostMapping("/reserve")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TicketDto> reserve(@Valid @RequestBody ReserveRequest request) {
        try {
            TicketDto ticket = reserveTicket.execute(request.toCommand());
            metrics.reservation("booked");
            return ApiResponse.success(ticket, "Booked successfully", HttpStatus.OK.value());
        } catch (RuntimeException exception) {
            metrics.reservation(ReservationOutcome.of(exception));
            throw exception;
        }
    }

    @PostMapping("/{id}/cancel")
    public TicketDto cancel(@PathVariable @Pattern(regexp = ID, message = "id must be a valid id") String id) {
        TicketDto ticket = cancelTicket.execute(id);
        String result = switch (ticket.paymentStatus()) {
            case "Refunded" -> "refunded";
            case "Unrefundable" -> "unrefundable";
            default -> Boolean.TRUE.equals(ticket.refundPending()) ? "pending" : "not_needed";
        };
        metrics.refund(result);
        return ticket;
    }

    /** `?page=1&limit=50` (máximo 200). El total llega en la cabecera X-Total-Count. */
    @GetMapping("/all")
    public ResponseEntity<List<TicketDto>> all(@RequestParam(required = false) @Min(1) Integer page,
                                               @RequestParam(required = false) @Min(1) @Max(200) Integer limit) {
        PageResult<TicketDto> result = listTickets.execute(page, limit);
        return ResponseEntity.ok().header("X-Total-Count", String.valueOf(result.total())).body(result.items());
    }

    @GetMapping("/{id}")
    public TicketDto byId(@PathVariable @Pattern(regexp = ID, message = "id must be a valid id") String id) {
        return getTicket.execute(id);
    }

    @GetMapping("/seats/{id}")
    public List<String> seats(@PathVariable @Pattern(regexp = ID, message = "id must be a valid id") String id) {
        return getOccupiedSeats.execute(id);
    }

    @GetMapping("/passenger/{document}")
    public PassengerBookingsDto passenger(@PathVariable
                                          @Pattern(regexp = "^[A-Za-z0-9]+$",
                                                  message = "id must be an alphanumeric document")
                                          String document) {
        try {
            return getPassengerBookings.execute(document);
        } catch (CatalogUnavailableException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }
}
