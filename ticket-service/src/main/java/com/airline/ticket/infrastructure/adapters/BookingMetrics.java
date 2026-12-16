package com.airline.ticket.infrastructure.adapters;

import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import org.springframework.stereotype.Component;

/** Métricas de negocio en formato Prometheus. */
@Component
public class BookingMetrics {

    private final PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

    public BookingMetrics() {
        new JvmMemoryMetrics().bindTo(registry);
        new ProcessorMetrics().bindTo(registry);
    }

    public void reservation(String outcome) {
        registry.counter("airline.reservations", "outcome", outcome).increment();
    }

    public void refund(String result) {
        registry.counter("airline.refunds", "result", result).increment();
    }

    public String scrape() {
        return registry.scrape();
    }
}
