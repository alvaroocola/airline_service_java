package com.airline.flight.domain.ports;

/** Registro de avisos ya procesados, para que repetirlos no tenga efecto (idempotencia). */
public interface ProcessedEventRepository {
    /** Devuelve false si la clave ya estaba registrada. */
    boolean register(String eventKey);
}
