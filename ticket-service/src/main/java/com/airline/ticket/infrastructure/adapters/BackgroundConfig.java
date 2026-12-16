package com.airline.ticket.infrastructure.adapters;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BackgroundConfig {

    /** Un hilo basta: las entregas van en orden. Spring llama a shutdown() al cerrar. */
    @Bean(destroyMethod = "shutdown")
    ExecutorService backgroundExecutor() {
        return Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "booking-background");
            thread.setDaemon(true);
            return thread;
        });
    }
}
