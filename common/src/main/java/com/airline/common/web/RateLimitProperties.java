package com.airline.common.web;

import jakarta.validation.constraints.Min;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Límites por IP y minuto. `routes` usa claves "MÉTODO /ruta". Con @Validated, un valor inválido
 * detiene el arranque con un mensaje claro.
 */
@Validated
@ConfigurationProperties(prefix = "airline.rate-limit")
public record RateLimitProperties(@Min(1) int defaultPerMinute, Map<String, Integer> routes) {

    public RateLimitProperties {
        defaultPerMinute = defaultPerMinute == 0 ? 120 : defaultPerMinute;
        routes = routes == null ? Map.of() : Map.copyOf(routes);
    }
}
