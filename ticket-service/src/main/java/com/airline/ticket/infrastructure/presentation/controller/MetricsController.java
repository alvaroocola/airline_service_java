package com.airline.ticket.infrastructure.presentation.controller;

import com.airline.ticket.infrastructure.adapters.BookingMetrics;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Apagado (404) mientras no haya METRICS_TOKEN; con él exige `Authorization: Bearer <token>`. */
@RestController
public class MetricsController {

    private final BookingMetrics metrics;
    private final String token;

    public MetricsController(BookingMetrics metrics, @Value("${airline.metrics-token:}") String token) {
        this.metrics = metrics;
        this.token = token;
    }

    @GetMapping(value = "/metrics", produces = "text/plain")
    public String scrape(@RequestHeader(value = "Authorization", required = false) String authorization) {
        // Comparación en tiempo constante, y el mismo 404 en los dos casos.
        if (token.isBlank() || authorization == null
                || !MessageDigest.isEqual(authorization.getBytes(StandardCharsets.UTF_8),
                ("Bearer " + token).getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not Found");
        }
        return metrics.scrape();
    }
}
