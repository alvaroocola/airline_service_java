package com.airline.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Ventana fija de un minuto por IP. El filtro es un singleton compartido por todas las peticiones:
 * por eso los contadores viven en un ConcurrentHashMap y se actualizan con `merge` (atómico).
 */
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitProperties limits;
    private final Clock clock;
    private final Map<String, Integer> counters = new ConcurrentHashMap<>();
    private volatile long currentWindow;

    public RateLimitFilter(RateLimitProperties limits, Clock clock) {
        this.limits = limits;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long window = clock.millis() / 60_000;
        if (window != currentWindow) {
            counters.clear();
            currentWindow = window;
        }

        String route = request.getMethod() + " " + request.getRequestURI();
        Integer routeLimit = limits.routes().get(route);
        String bucket = clientIp(request) + "|" + (routeLimit == null ? "*" : route);
        int used = counters.merge(bucket, 1, Integer::sum);

        if (used > (routeLimit == null ? limits.defaultPerMinute() : routeLimit)) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":false,\"message\":\"Too many requests\",\"error\":\"Too Many Requests\",\"httpStatus\":429}");
            return;
        }
        chain.doFilter(request, response);
    }

    /** Detrás del proxy del frontend la IP real es la última que añadió él a X-Forwarded-For. */
    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded == null || forwarded.isBlank()) {
            return request.getRemoteAddr();
        }
        String[] hops = forwarded.split(",");
        return hops[hops.length - 1].trim();
    }
}
