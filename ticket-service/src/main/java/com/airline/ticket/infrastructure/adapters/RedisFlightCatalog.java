package com.airline.ticket.infrastructure.adapters;

import com.airline.common.messaging.MessageClient;
import com.airline.common.messaging.MessagingException;
import com.airline.ticket.domain.entities.FlightQuote;
import com.airline.ticket.domain.exceptions.CatalogUnavailableException;
import com.airline.ticket.domain.ports.FlightCatalog;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Recuerda la última tarifa de cada vuelo: reservar sigue funcionando unos minutos si flight-service cae. */
@Component
public class RedisFlightCatalog implements FlightCatalog {

    static final Duration FRESH = Duration.ofSeconds(60);
    static final Duration STALE = Duration.ofMinutes(10);

    private record Cached(FlightQuote quote, Instant at) {
    }

    private final MessageClient messages;
    private final ObjectMapper mapper;
    private final Clock clock;
    private final Map<String, Cached> cache = new ConcurrentHashMap<>();

    public RedisFlightCatalog(MessageClient messages, ObjectMapper mapper, Clock clock) {
        this.messages = messages;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public Optional<FlightQuote> quote(String flightId) {
        Instant now = clock.instant();
        Cached cached = cache.get(flightId);
        if (cached != null && cached.at().plus(FRESH).isAfter(now)) {
            return Optional.of(cached.quote());
        }
        try {
            JsonNode response = messages.send("FlightQuote", Map.of("flightId", flightId), Duration.ofSeconds(5));
            if (response.isNull() || response.isMissingNode()) {
                cache.remove(flightId);
                return Optional.empty();
            }
            FlightQuote quote = mapper.treeToValue(response, FlightQuote.class);
            cache.put(flightId, new Cached(quote, now));
            return Optional.of(quote);
        } catch (MessagingException exception) {
            if (cached != null && cached.at().plus(STALE).isAfter(now)) {
                return Optional.of(cached.quote());
            }
            throw new CatalogUnavailableException(exception.getMessage());
        }
    }
}
