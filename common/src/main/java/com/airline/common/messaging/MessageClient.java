package com.airline.common.messaging;

import java.time.Duration;
import tools.jackson.databind.JsonNode;

/** Puerto de mensajería petición/respuesta entre servicios. */
public interface MessageClient {
    /** Envía `data` al patrón y espera la respuesta. Lanza MessagingException si no llega a tiempo. */
    JsonNode send(String pattern, Object data, Duration timeout);
}
