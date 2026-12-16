package com.airline.ticket.infrastructure.adapters;

import com.airline.common.messaging.MessageClient;
import com.airline.common.messaging.MessagingException;
import com.airline.ticket.domain.entities.InventoryAction;
import com.airline.ticket.domain.entities.InventoryChange;
import com.airline.ticket.domain.ports.InventoryGateway;
import java.time.Duration;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Petición y respuesta, no "publicar y olvidar": sin confirmación se reintenta. */
@Component
public class RedisInventoryGateway implements InventoryGateway {

    private final MessageClient messages;

    public RedisInventoryGateway(MessageClient messages) {
        this.messages = messages;
    }

    @Override
    public void deliver(InventoryChange change) {
        String pattern = change.action() == InventoryAction.RESERVE ? "TicketBooked" : "TicketCanceled";
        // `id` es el vuelo: el nombre viene del contrato original.
        Map<String, Object> event = Map.of("ticketId", change.ticketId(), "id", change.flightId(),
                "amount", change.amount());
        if (!messages.send(pattern, event, Duration.ofSeconds(5)).hasNonNull("result")) {
            throw new MessagingException("Unexpected inventory response for " + pattern);
        }
    }
}
