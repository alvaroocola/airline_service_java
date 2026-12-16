package com.airline.ticket.domain.ports;

import java.time.Duration;

/** Arrendamiento con caducidad: de varias réplicas, solo una ejecuta a la vez una tarea periódica. */
public interface LeaseRepository {
    boolean acquire(String name, String owner, Duration ttl);
}
