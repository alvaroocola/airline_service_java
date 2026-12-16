package com.airline.ticket.infrastructure.adapters;

import com.airline.common.messaging.MessageClient;
import com.airline.common.messaging.MessagingException;
import com.airline.ticket.domain.exceptions.CatalogUnavailableException;
import com.airline.ticket.domain.ports.FlightDirectory;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class RedisFlightDirectory implements FlightDirectory {

    private final MessageClient messages;
    private final ObjectMapper mapper;

    public RedisFlightDirectory(MessageClient messages, ObjectMapper mapper) {
        this.messages = messages;
        this.mapper = mapper;
    }

    @Override
    public List<Map<String, Object>> findByIds(List<String> flightIds) {
        try {
            JsonNode response = messages.send("PassengerTickets", Map.of("flights", flightIds), Duration.ofSeconds(5));
            if (response.path("httpStatus").asInt(0) != 200) {
                throw new CatalogUnavailableException("Unexpected response from flight-service");
            }
            return mapper.readValue(response.path("data").toString(), new TypeReference<>() {
            });
        } catch (MessagingException exception) {
            throw new CatalogUnavailableException(exception.getMessage());
        }
    }
}
