package com.airline.ticket.infrastructure.adapters;

import com.airline.common.messaging.MessageClient;
import com.airline.common.messaging.MessagingException;
import com.airline.ticket.domain.exceptions.PaymentUnavailableException;
import com.airline.ticket.domain.ports.PaymentGateway;
import java.time.Duration;
import java.util.Map;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
public class RedisPaymentGateway implements PaymentGateway {

    static final Duration TIMEOUT = Duration.ofSeconds(8);

    private final MessageClient messages;

    public RedisPaymentGateway(MessageClient messages) {
        this.messages = messages;
    }

    @Override
    public ChargeResult charge(ChargeRequest request) {
        JsonNode response = send("TicketReserved", request);
        int status = response.path("httpStatus").asInt(0);
        if (status == 200) {
            return new ChargeResult(true, null);
        }
        if (status == 402) {
            return new ChargeResult(false, response.path("message").asString("Payment declined"));
        }
        // Cualquier otra respuesta es un fallo interno: no se sabe si se cobró.
        throw new PaymentUnavailableException(response.path("message").asString("Unexpected payment response"));
    }

    @Override
    public RefundResult refund(String ticketId) {
        JsonNode response = send("TicketRefund", Map.of("ticketId", ticketId));
        return switch (response.path("httpStatus").asInt(0)) {
            case 200 -> RefundResult.REFUNDED;
            case 404 -> RefundResult.NO_PAYMENT;
            default -> throw new PaymentUnavailableException("Unexpected refund response");
        };
    }

    /** MessagingException (infraestructura) se traduce a una excepción del dominio. */
    private JsonNode send(String pattern, Object data) {
        try {
            return messages.send(pattern, data, TIMEOUT);
        } catch (MessagingException exception) {
            throw new PaymentUnavailableException(exception.getMessage());
        }
    }
}
