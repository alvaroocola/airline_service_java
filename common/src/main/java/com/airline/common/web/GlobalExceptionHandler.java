package com.airline.common.web;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

/**
 * Errores comunes a todos los servicios. Cada servicio añade su propio @RestControllerAdvice para las
 * excepciones de su dominio; este va el último (LOWEST_PRECEDENCE) y recoge lo que quede.
 */
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** @Valid sobre un @RequestBody o un objeto de consulta: se devuelven todos los errores a la vez. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException exception) {
        List<String> messages = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .toList();
        return build(HttpStatus.BAD_REQUEST, messages);
    }

    /** Validaciones sobre @PathVariable o @RequestParam. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> invalidParameter(HandlerMethodValidationException exception) {
        List<String> messages = exception.getAllErrors().stream()
                .map(error -> String.valueOf(error.getDefaultMessage()))
                .toList();
        return build(HttpStatus.BAD_REQUEST, messages);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> unreadable(Exception exception) {
        return build(HttpStatus.BAD_REQUEST, "Malformed request");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> status(ResponseStatusException exception) {
        return build(exception.getStatusCode(), String.valueOf(exception.getReason()));
    }

    /** El resto de errores de Spring MVC (404 de ruta, 405, 415) conservan su código. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unexpected(Exception exception) {
        if (exception instanceof ErrorResponseException web) {
            return build(web.getStatusCode(), web.getBody().getDetail());
        }
        if (exception instanceof org.springframework.web.ErrorResponse web) {
            return build(web.getStatusCode(), web.getBody().getDetail());
        }
        // Un error inesperado nunca filtra su mensaje ni su traza al cliente.
        log.error("Unexpected error", exception);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
    }

    private ResponseEntity<ErrorResponse> build(HttpStatusCode code, Object message) {
        HttpStatus known = HttpStatus.resolve(code.value());
        String label = known == null ? "Error" : known.getReasonPhrase();
        return ResponseEntity.status(code).body(ErrorResponse.of(code.value(), label, message));
    }
}
