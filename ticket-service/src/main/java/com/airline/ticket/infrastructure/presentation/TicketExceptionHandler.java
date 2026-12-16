package com.airline.ticket.infrastructure.presentation;

import com.airline.common.web.ErrorResponse;
import com.airline.ticket.domain.exceptions.CatalogUnavailableException;
import com.airline.ticket.domain.exceptions.FlightNotFoundException;
import com.airline.ticket.domain.exceptions.FlightUnavailableException;
import com.airline.ticket.domain.exceptions.InvalidBookingException;
import com.airline.ticket.domain.exceptions.PaymentDeclinedException;
import com.airline.ticket.domain.exceptions.PaymentUnavailableException;
import com.airline.ticket.domain.exceptions.PriceChangedException;
import com.airline.ticket.domain.exceptions.SeatUnavailableException;
import com.airline.ticket.domain.exceptions.TicketNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce errores del dominio a HTTP. `message` es un texto fijo que el frontend usa para distinguirlos
 * y `error` lleva el detalle.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TicketExceptionHandler {

    @ExceptionHandler(InvalidBookingException.class)
    public ResponseEntity<ErrorResponse> invalid(RuntimeException e) {
        return build(HttpStatus.BAD_REQUEST, "Invalid booking", e);
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    public ResponseEntity<ErrorResponse> declined(RuntimeException e) {
        return build(HttpStatus.PAYMENT_REQUIRED, "Payment declined", e);
    }

    @ExceptionHandler(SeatUnavailableException.class)
    public ResponseEntity<ErrorResponse> seatTaken(RuntimeException e) {
        return build(HttpStatus.CONFLICT, "Seats not available", e);
    }

    @ExceptionHandler(PriceChangedException.class)
    public ResponseEntity<ErrorResponse> priceChanged(RuntimeException e) {
        return build(HttpStatus.CONFLICT, "Price changed", e);
    }

    @ExceptionHandler(FlightUnavailableException.class)
    public ResponseEntity<ErrorResponse> flightUnavailable(RuntimeException e) {
        return build(HttpStatus.CONFLICT, "Flight not available", e);
    }

    @ExceptionHandler(FlightNotFoundException.class)
    public ResponseEntity<ErrorResponse> flightNotFound(RuntimeException e) {
        return build(HttpStatus.NOT_FOUND, "Flight not found", e);
    }

    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ErrorResponse> ticketNotFound(RuntimeException e) {
        return build(HttpStatus.NOT_FOUND, "Ticket not found", e);
    }

    @ExceptionHandler(PaymentUnavailableException.class)
    public ResponseEntity<ErrorResponse> paymentDown(RuntimeException e) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Payment unavailable", e);
    }

    @ExceptionHandler(CatalogUnavailableException.class)
    public ResponseEntity<ErrorResponse> flightsDown(RuntimeException e) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Flight service unavailable", e);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, RuntimeException exception) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), exception.getMessage(), message));
    }
}
